package com.heroku.chat.controller;

import com.heroku.chat.entity.Conversation;
import com.heroku.chat.service.ConversationService;
import com.heroku.chat.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;
    private final CurrentUserService currentUserService;

    /** GET /api/conversations – danh sách cuộc trò chuyện của user hiện tại */
    @GetMapping
    public ResponseEntity<List<Conversation>> list(@AuthenticationPrincipal UserDetails principal) {
        UUID callerId = currentUserService.resolveId(principal);
        return ResponseEntity.ok(conversationService.getConversationsForUser(callerId));
    }

    /** POST /api/conversations – tạo hoặc lấy hội thoại với target user */
    @PostMapping
    public ResponseEntity<Conversation> create(@RequestBody Map<String, UUID> body,
                                               @AuthenticationPrincipal UserDetails principal) {
        UUID callerId = currentUserService.resolveId(principal);
        UUID targetUserId = body.get("targetUserId");
        return ResponseEntity.ok(conversationService.getOrCreate(callerId, targetUserId));
    }
}
