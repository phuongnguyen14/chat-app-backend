package com.heroku.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

public class MessageDto {

    @Data
    public static class SendRequest {
        @NotNull
        private UUID conversationId;
        @NotBlank
        private String content;
    }

    @Data
    public static class MessageResponse {
        private UUID id;
        private UUID conversationId;
        private UUID senderId;
        private String content;
        private String status;
        private Instant createdAt;
    }
}
