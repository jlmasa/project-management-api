package com.jlmasa.pms_backend.messaging.realtime;

import com.jlmasa.pms_backend.messaging.domain.Conversation;
import com.jlmasa.pms_backend.messaging.dto.MessageResponse;
import com.jlmasa.pms_backend.messaging.policy.MessagingPolicy;
import com.jlmasa.pms_backend.messaging.repository.ConversationParticipantRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class MessagePublisher {

    private final SimpMessagingTemplate messagingTemplate;
    private final ConversationParticipantRepository participantRepository;
    private final MessagingPolicy messagingPolicy;
    private final StaleSubscriptionRegistry subscriptionRegistry;
    public MessagePublisher(SimpMessagingTemplate messagingTemplate, ConversationParticipantRepository participantRepository,
                            MessagingPolicy messagingPolicy, StaleSubscriptionRegistry subscriptionRegistry) {

        this.messagingTemplate = messagingTemplate;
        this.participantRepository = participantRepository;
        this.messagingPolicy = messagingPolicy;
        this.subscriptionRegistry = subscriptionRegistry;

    }


    public void publishNewMessage(Conversation conversation, MessageResponse payload) {

        for (UUID membershipId : subscriptionRegistry.subscribersOf(conversation.getId())) {

            boolean stillEligible = messagingPolicy.canRead(membershipId, conversation).allowed();
            if (!stillEligible) {
                subscriptionRegistry.remove(conversation.getId(), membershipId);
                continue;
            }
            messagingTemplate.convertAndSendToUser(membershipId.toString(), "/topic/conversations/" +
                     conversation.getId(), payload);
        }

    }
    public record ConversationEvent(String event) {}
    public void publishConversationClosed(UUID conversationId) {
        messagingTemplate.convertAndSend("/topic/conversations/" + conversationId,
                new ConversationEvent("closed"));
        subscriptionRegistry.removeAll(conversationId);
    }
}
