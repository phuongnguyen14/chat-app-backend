package com.heroku.chat.repository;

import com.heroku.chat.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    @Query("""
        SELECT c FROM Conversation c
        WHERE c.id IN (
            SELECT cp.conversationId FROM ConversationParticipant cp WHERE cp.userId = :userId
        )
        ORDER BY c.createdAt DESC
        """)
    List<Conversation> findByUserId(@Param("userId") UUID userId);

    @Query("""
        SELECT c FROM Conversation c
        WHERE c.id IN (
            SELECT cp1.conversationId FROM ConversationParticipant cp1 WHERE cp1.userId = :userId1
        )
        AND c.id IN (
            SELECT cp2.conversationId FROM ConversationParticipant cp2 WHERE cp2.userId = :userId2
        )
        """)
    Optional<Conversation> findBetweenUsers(@Param("userId1") UUID userId1, @Param("userId2") UUID userId2);
}
