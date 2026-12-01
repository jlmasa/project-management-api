package com.jlmasa.pms_backend.messaging.realtime;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class StaleSubscriptionRegistry {

    private final java.util.Map<UUID, Set<UUID>> subscribersByConversation = new ConcurrentHashMap<>();

    public void add(UUID conversationId, UUID membershipId){
        subscribersByConversation.computeIfAbsent(conversationId, k -> ConcurrentHashMap.newKeySet()).add(membershipId);
    }

    public void remove(UUID conversationId, UUID membershipId){
        subscribersByConversation.getOrDefault(conversationId, Set.of()).remove(membershipId);
    }

    public void removeAll(UUID conversationId){
        subscribersByConversation.remove(conversationId);
    }
    public void removeMembershipEverywhere(UUID membershipId){
        subscribersByConversation.values().forEach(set -> set.remove(membershipId));
    }
    public Set<UUID> subscribersOf(UUID conversationId){
        return Set.copyOf(subscribersByConversation.getOrDefault(conversationId, Set.of()));
    }
}
