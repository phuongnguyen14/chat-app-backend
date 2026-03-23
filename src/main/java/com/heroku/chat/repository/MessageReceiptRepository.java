package com.heroku.chat.repository;

import com.heroku.chat.entity.Message;
import com.heroku.chat.entity.MessageReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface MessageReceiptRepository extends JpaRepository<MessageReceipt, MessageReceipt.ReceiptId> {

    Optional<MessageReceipt> findByMessageIdAndUserId(UUID messageId, UUID userId);

    @Modifying
    @Query("""
        UPDATE MessageReceipt r
        SET r.status = :status
        WHERE r.messageId = :messageId AND r.userId = :userId
        """)
    int updateStatus(
            @Param("messageId") UUID messageId,
            @Param("userId") UUID userId,
            @Param("status") Message.MessageStatus status);
}
