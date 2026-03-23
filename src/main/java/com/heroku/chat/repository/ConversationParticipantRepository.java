package com.heroku.chat.repository;

import com.heroku.chat.entity.ConversationParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConversationParticipantRepository
        extends JpaRepository<ConversationParticipant, ConversationParticipant.ParticipantId> {

    List<ConversationParticipant> findByConversationId(UUID conversationId);
}
