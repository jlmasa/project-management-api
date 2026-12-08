package com.jlmasa.pms_backend.messaging.service;

import com.jlmasa.pms_backend.audit.repository.ActivityLogRepository;
import com.jlmasa.pms_backend.audit.repository.AuditLogRepository;
import com.jlmasa.pms_backend.identity.repository.MembershipRoleRepository;
import com.jlmasa.pms_backend.identity.repository.OrganizationMembershipRepository;
import com.jlmasa.pms_backend.messaging.domain.Conversation;
import com.jlmasa.pms_backend.messaging.domain.Message;
import com.jlmasa.pms_backend.messaging.domain.MessageMention;
import com.jlmasa.pms_backend.messaging.domain.MessageType;
import com.jlmasa.pms_backend.messaging.dto.MessageResponse;
import com.jlmasa.pms_backend.messaging.policy.MessagingDecision;
import com.jlmasa.pms_backend.messaging.policy.MessagingPolicy;
import com.jlmasa.pms_backend.messaging.realtime.MessagePublisher;
import com.jlmasa.pms_backend.messaging.repository.ConversationRepository;
import com.jlmasa.pms_backend.messaging.repository.MessageAttachmentRepository;
import com.jlmasa.pms_backend.messaging.repository.MessageMentionRepository;
import com.jlmasa.pms_backend.messaging.repository.MessageRepository;
import com.jlmasa.pms_backend.notification.domain.ActivityLog;
import com.jlmasa.pms_backend.audit.domain.AuditLog;
import com.jlmasa.pms_backend.project.repository.ProjectRepository;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;


import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class MessageService {

   private static final int MAX_BODY_LENGTH = 10000;

   private final ConversationRepository conversationRepository;
   private final MessageRepository messageRepository;
   private final OrganizationMembershipRepository membershipRepository;
   private final MessagingPolicy messagingPolicy;
   private final ActivityLogRepository activityLogRepository;
   private final AuditLogRepository auditLogRepository;

   private final MessageMentionRepository mentionRepository;
   private final MessageAttachmentService attachmentService;
   private final Clock clock;

    private final MessagePublisher messagePublisher;

    public MessageService(ConversationRepository conversationRepository, MessageRepository messageRepository,
                         OrganizationMembershipRepository membershipRepository, MessagingPolicy messagingPolicy,
                         ActivityLogRepository  activityLogRepository, AuditLogRepository auditLogRepository,
                         MessageMentionRepository mentionRepository, MessageAttachmentService attachmentService,
                         Clock clock, MessagePublisher messagePublisher){
       this.conversationRepository = conversationRepository;
       this.messageRepository = messageRepository;
       this.membershipRepository = membershipRepository;
       this.messagingPolicy = messagingPolicy;
       this.mentionRepository = mentionRepository;
       this.attachmentService = attachmentService;
       this.activityLogRepository = activityLogRepository;
       this.auditLogRepository = auditLogRepository;

       this.clock = clock;
        this.messagePublisher = messagePublisher;
    }

   @Transactional
    public Message send(PmsPrincipal principal, UUID conversationId, String body, MessageType messageType,
                        UUID parentMessageId, List<UUID> mentionedMembershipIds, List<UUID> attachmentFileVersionIds){
       validateInput(body, messageType, attachmentFileVersionIds);

       Conversation conversation = conversationRepository.findByIdForUpdate(conversationId)
               .orElseThrow(()->denied(principal, "MESSAGE_SEND_DENIED", "CONVERSATION_NOT_FOUND"));

       if (!conversation.getOrganizationId().equals(principal.organizationId())){
           throw denied(principal, "MESSAGE_SEND_DENIED", "CONVERSATION_NOT_FOUND");
       }
       MessagingDecision decision = messagingPolicy.canSend(principal.membershipId(), conversation);
       if (!decision.allowed()){
           throw denied(principal, "MESSAGE_SEND_DENIED", decision.reasonCode());
       }
       if (parentMessageId != null){
           Message parent = messageRepository.findById(parentMessageId).orElseThrow();
           if (!parent.getConversation().getId().equals(conversationId)){
               throw new IllegalArgumentException("parentMessageId must be in the same conversation.");
           }
       }
       for (UUID mentioned : mentionedMembershipIds == null ? List.<UUID>of() : mentionedMembershipIds){
           MessagingDecision mentionedDecision = messagingPolicy.canMention(mentioned, conversation);
           if (!mentionedDecision.allowed()){
               throw denied(principal, "MESSAGE_SEND_DENIED", "MENTIONED_" + mentionedDecision.reasonCode());
           }
       }

       Message message = new Message(conversation, principal.membershipId(), body, clock.instant());
       if (messageType != null){
           message.withType(messageType);
       }
       if (parentMessageId != null){
           message.replyTo(messageRepository.getReferenceById(parentMessageId));
       }
       message = messageRepository.save(message);
       for (UUID mentioned : mentionedMembershipIds == null ? List.<UUID>of(): mentionedMembershipIds) {
           mentionRepository.save(new MessageMention(message, mentioned, clock.instant()));
       }
       for (UUID versionId : attachmentFileVersionIds == null ? List.<UUID>of() : attachmentFileVersionIds){
           attachmentService.attachInternal(principal, message.getId(), versionId);
       }

       ActivityLog activity = new ActivityLog(null, "MESSAGE_SENT", principal.membershipId(), clock.instant());
       activity.withProjectAndTask(null, conversation.getTaskId());
       activityLogRepository.save(activity);

       MessageResponse payload = new MessageResponse(
               message.getId(),
               conversationId,
               displayNameOf(message.getSenderMembershipId()),
               message.getBody(),
               message.getMessageType().name(),
               message.getCreatedAt());

       TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
           public void afterCommit(){
                messagePublisher.publishNewMessage(conversation, payload);
            }
       });
       return message;
   }

   private void validateInput(String body, MessageType messageType, List<UUID> attachmentFileVersionIds){
       boolean hasAttachment = attachmentFileVersionIds != null && !attachmentFileVersionIds.isEmpty();
       if (messageType == MessageType.TEXT && (body == null || body.isBlank())){
           throw new IllegalArgumentException("body is required for TEXT messages.");
       }
       if (messageType == MessageType.FILE && (body == null || body.isBlank()) && !hasAttachment){
           throw new IllegalArgumentException("A FILE  message needs either a body or at least one attachment.");
       }
       if (messageType == MessageType.SYSTEM){
           throw new IllegalArgumentException("messageType SYSTEM may not be sent by a client.");
       }
       if (body != null && body.length() > MAX_BODY_LENGTH){
           throw new IllegalArgumentException("body exceeds the maximum length of " +MAX_BODY_LENGTH+ ".");
       }
   }

   private AccessDeniedException denied(PmsPrincipal principal, String action, String reasonCode){
       AuditLog event = new AuditLog(principal.organizationId(), action, "messages", null,  clock.instant());
       event.withActor(principal.membershipId());
       event.withDetails("{\"reason\":\"" + reasonCode + "\"}");
       auditLogRepository.save(event);
       return new AccessDeniedException(reasonCode);
   }
   @Transactional(readOnly = true)
    public String displayNameOf(UUID membershipId){
       return membershipRepository.findById(membershipId)
               .map(m -> m.getUser().getDisplayName()).orElse("Unknown");
   }

   @Transactional
    public void softDelete(PmsPrincipal principal, UUID messageId){
        Message message = messageRepository.findById(messageId).orElseThrow();
        boolean isSender = message.getSenderMembershipId().equals(principal.membershipId());
        if(!isSender){
            throw new AccessDeniedException("Only the sender or a moderator may delete this message.");
        }
        MessagingDecision decision = messagingPolicy.canSend(principal.membershipId(), message.getConversation());
        if (!decision.allowed()){
            throw denied(principal, "MESSAGE_DELETE_DENIED", decision.reasonCode());
        }
        message.softDelete(clock.instant());
   }
}
