package com.heroku.chat.service;

import com.heroku.chat.entity.Conversation;
import com.heroku.chat.entity.ConversationParticipant;
import com.heroku.chat.repository.ConversationParticipantRepository;
import com.heroku.chat.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ConversationParticipantRepository participantRepository;

    public List<Conversation> getConversationsForUser(UUID userId) {
        return conversationRepository.findByUserId(userId);
    }

    @Transactional
    public Conversation getOrCreate(UUID userId1, UUID userId2) {
        return conversationRepository.findBetweenUsers(userId1, userId2)
                .orElseGet(() -> {
                    Conversation conv = conversationRepository.save(new Conversation());
                    participantRepository.save(
                            ConversationParticipant.builder()
                                    .conversationId(conv.getId())
                                    .userId(userId1).build());
                    participantRepository.save(
                            ConversationParticipant.builder()
                                    .conversationId(conv.getId())
                                    .userId(userId2).build());
                    return conv;
                });
    }
}
