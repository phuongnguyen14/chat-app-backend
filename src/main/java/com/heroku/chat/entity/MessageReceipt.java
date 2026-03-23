package com.heroku.chat.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "message_receipts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@IdClass(MessageReceipt.ReceiptId.class)
public class MessageReceipt {

    @Id
    @Column(name = "message_id")
    private UUID messageId;

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Message.MessageStatus status = Message.MessageStatus.DELIVERED;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReceiptId implements Serializable {
        private UUID messageId;
        private UUID userId;
    }
}
