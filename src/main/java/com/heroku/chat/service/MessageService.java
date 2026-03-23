package com.heroku.chat.service;

import com.heroku.chat.dto.MessageDto;
import com.heroku.chat.entity.Message;
import com.heroku.chat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MessageDto.MessageResponse send(UUID senderId, MessageDto.SendRequest req) {
        Message message = Message.builder()
                .conversationId(req.getConversationId())
                .senderId(senderId)
                .content(req.getContent())
                .build();
        message = messageRepository.save(message);

        // Push realtime to subscribers
        MessageDto.MessageResponse response = toResponse(message);
        messagingTemplate.convertAndSend(
                "/topic/messages/" + req.getConversationId(), response);

        return response;
    }

    public List<MessageDto.MessageResponse> getHistory(UUID conversationId) {
        return messageRepository
                .findByConversationIdOrderByCreatedAtAsc(conversationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private MessageDto.MessageResponse toResponse(Message m) {
        var res = new MessageDto.MessageResponse();
        res.setId(m.getId());
        res.setConversationId(m.getConversationId());
        res.setSenderId(m.getSenderId());
        res.setContent(m.getContent());
        res.setStatus(m.getStatus().name());
        res.setCreatedAt(m.getCreatedAt());
        return res;
    }
}
