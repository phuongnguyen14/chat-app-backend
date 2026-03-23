package com.heroku.chat.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

public class ReadStatusDto {

    @Data
    @AllArgsConstructor
    public static class UnreadCountResponse {
        private UUID conversationId;
        private long unreadCount;
    }

    /** Push qua WebSocket /topic/messages/{conversationId}/read */
    @Data
    @AllArgsConstructor
    public static class ReadEventResponse {
        private UUID conversationId;
        private UUID readByUserId;
        private int markedCount;   // số message vừa được đánh dấu đã đọc
    }
}
