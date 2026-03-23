package com.heroku.chat.repository;

import com.heroku.chat.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    List<Message> findByConversationIdOrderByCreatedAtAsc(UUID conversationId);

    /**
     * Lấy danh sách message chưa đọc trong conversation cho user.
     * Truyền readStatus qua @Param thay vì hardcode enum trong JPQL
     * (Hibernate 6.4 ANTLR parser không xử lý được nested enum path đầy đủ).
     */
    @Query("""
        SELECT m FROM Message m
        WHERE m.conversationId = :conversationId
          AND m.senderId != :userId
          AND NOT EXISTS (
              SELECT r FROM MessageReceipt r
              WHERE r.messageId = m.id
                AND r.userId = :userId
                AND r.status = :readStatus
          )
        ORDER BY m.createdAt ASC
        """)
    List<Message> findUnreadMessages(
            @Param("conversationId") UUID conversationId,
            @Param("userId") UUID userId,
            @Param("readStatus") Message.MessageStatus readStatus);

    /**
     * Đếm số message chưa đọc – dùng cho unread count badge.
     */
    @Query("""
        SELECT COUNT(m) FROM Message m
        WHERE m.conversationId = :conversationId
          AND m.senderId != :userId
          AND NOT EXISTS (
              SELECT r FROM MessageReceipt r
              WHERE r.messageId = m.id
                AND r.userId = :userId
                AND r.status = :readStatus
          )
        """)
    long countUnreadMessages(
            @Param("conversationId") UUID conversationId,
            @Param("userId") UUID userId,
            @Param("readStatus") Message.MessageStatus readStatus);
}
