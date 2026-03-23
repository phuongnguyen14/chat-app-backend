package com.heroku.chat.controller;

import com.heroku.chat.dto.MessageDto;
import com.heroku.chat.dto.ReadStatusDto;
import com.heroku.chat.service.CurrentUserService;
import com.heroku.chat.service.MessageService;
import com.heroku.chat.service.ReadStatusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final ReadStatusService readStatusService;
    private final CurrentUserService currentUserService;

    /** GET /api/messages/{conversationId} – lịch sử tin nhắn */
    @GetMapping("/{conversationId}")
    public ResponseEntity<List<MessageDto.MessageResponse>> history(@PathVariable UUID conversationId) {
        return ResponseEntity.ok(messageService.getHistory(conversationId));
    }

    /** GET /api/messages/{conversationId}/unread – đếm tin chưa đọc */
    @GetMapping("/{conversationId}/unread")
    public ResponseEntity<ReadStatusDto.UnreadCountResponse> unreadCount(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal UserDetails principal) {
        UUID userId = currentUserService.resolveId(principal);
        long count = readStatusService.getUnreadCount(conversationId, userId);
        return ResponseEntity.ok(new ReadStatusDto.UnreadCountResponse(conversationId, count));
    }

    /** POST /api/messages/{conversationId}/read – đánh dấu đã đọc tất cả */
    @PostMapping("/{conversationId}/read")
    public ResponseEntity<ReadStatusDto.UnreadCountResponse> markAsRead(
            @PathVariable UUID conversationId,
            @AuthenticationPrincipal UserDetails principal) {
        UUID userId = currentUserService.resolveId(principal);
        readStatusService.markAsRead(conversationId, userId);
        return ResponseEntity.ok(new ReadStatusDto.UnreadCountResponse(conversationId, 0));
    }

    /** POST /api/messages – gửi message qua REST */
    @PostMapping
    public ResponseEntity<MessageDto.MessageResponse> send(
            @Valid @RequestBody MessageDto.SendRequest req,
            @AuthenticationPrincipal UserDetails principal) {
        UUID senderId = currentUserService.resolveId(principal);
        return ResponseEntity.ok(messageService.send(senderId, req));
    }

    /** WebSocket: /app/chat.send – gửi message qua STOMP */
    @MessageMapping("/chat.send")
    public void wsSend(@Payload MessageDto.SendRequest req, Principal principal) {
        if (principal == null) return;
        UserDetails userDetails = (UserDetails) ((org.springframework.security.authentication
                .UsernamePasswordAuthenticationToken) principal).getPrincipal();
        UUID senderId = currentUserService.resolveId(userDetails);
        messageService.send(senderId, req);
    }
}
