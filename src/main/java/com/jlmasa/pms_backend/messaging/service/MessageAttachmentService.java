package com.jlmasa.pms_backend.messaging.service;

import com.jlmasa.pms_backend.audit.repository.AuditLogRepository;
import com.jlmasa.pms_backend.files.domain.MessageAttachment;
import com.jlmasa.pms_backend.files.repository.FileVersionRepository;
import com.jlmasa.pms_backend.messaging.domain.Conversation;
import com.jlmasa.pms_backend.messaging.domain.Message;
import com.jlmasa.pms_backend.messaging.policy.MessagingPolicy;
import com.jlmasa.pms_backend.messaging.repository.ConversationRepository;
import com.jlmasa.pms_backend.messaging.repository.MessageAttachmentRepository;
import com.jlmasa.pms_backend.messaging.repository.MessageRepository;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;


@Service
public class MessageAttachmentService {

    private final MessageAttachmentRepository attachmentRepository;
    private final FileVersionRepository fileVersionRepository;
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final MessagingPolicy messagingPolicy;
    private final AuditLogRepository auditLogRepository;
    private final Clock clock;

    public MessageAttachmentService(MessageAttachmentRepository attachmentRepository,
                                    FileVersionRepository fileVersionRepository, MessageRepository messageRepository,
                                    ConversationRepository conversationRepository, MessagingPolicy messagingPolicy,
                                    AuditLogRepository auditLogRepository, Clock clock){
        this.attachmentRepository = attachmentRepository;
        this.fileVersionRepository = fileVersionRepository;
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.messagingPolicy = messagingPolicy;
        this.auditLogRepository = auditLogRepository;
        this.clock = clock;
    }

    @Transactional
    public MessageAttachment attach(PmsPrincipal principal, UUID conversationId, UUID messageId, UUID fileVersionId){
        Conversation conversation = conversationRepository.findById(conversationId)
                .filter(c -> c.getOrganizationId().equals(principal.organizationId()))
                .orElseThrow(()-> new AccessDeniedException("Conversation not found."));
        Message message = messageRepository.findById(messageId)
                .filter(m -> m.getConversation().getId().equals(conversationId))
                .orElseThrow(()-> new AccessDeniedException("Message not found."));
        if (!message.getSenderMembershipId().equals(principal.membershipId())){
            throw new AccessDeniedException("Only the sender can attach files to a message.");
        }
        var decision = messagingPolicy.canSend(principal.membershipId(),conversation);
        if (!decision.allowed()){
            audit(principal,"ATTACHMENT_DENIED", fileVersionId);
        }
    }
}
