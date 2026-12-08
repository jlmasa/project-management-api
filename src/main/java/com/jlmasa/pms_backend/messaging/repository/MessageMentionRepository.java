// messaging/repository/MessageMentionRepository.java (full file)
package com.jlmasa.pms_backend.messaging.repository;

import com.jlmasa.pms_backend.messaging.domain.MessageMention;
import com.jlmasa.pms_backend.messaging.domain.MessageMentionId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MessageMentionRepository extends JpaRepository<MessageMention, MessageMentionId> {
    List<MessageMention> findByIdMessageId(UUID messageId);

    @Query("""
        select mm from MessageMention mm
        join fetch mm.message m
        join fetch m.conversation
        where mm.id.mentionedMembershipId = :membershipId
          and m.deletedAt is null
        order by mm.createdAt desc
""")
    List<MessageMention> findRecentForMembership(@Param("membershipId") UUID membershipId, Pageable pageable);
}