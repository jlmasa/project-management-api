package com.jlmasa.pms_backend.integration.repository;

import com.jlmasa.pms_backend.integration.domain.ConversationSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConversationSummaryRepository extends JpaRepository<ConversationSummary, UUID> {
    List<ConversationSummary> findByConversationId(UUID conversationId);
}
