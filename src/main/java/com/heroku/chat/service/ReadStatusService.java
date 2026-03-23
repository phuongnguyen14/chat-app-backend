package com.heroku.chat.service;

import com.heroku.chat.dto.ReadStatusDto;
import com.heroku.chat.entity.Message;
import com.heroku.chat.entity.MessageReceipt;
import com.heroku.chat.repository.MessageReceiptRepository;
import com.heroku.chat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Xử lý logic đọc tin nhắn:
 * - Đếm unread count (JPQL NOT EXISTS subquery)
 * - Mark as read: upsert MessageReceipt → READ, push WS event
 *
 * Công nghệ:
 * - Spring Data JPA (JPQL) cho truy vấn unread
 * - MessageReceipt entity làm bảng tracking trạng thái đọc theo từng user
 * - SimpMessagingTemplate (Spring WebSocket) push realtime ReadEvent
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReadStatusService {

    private final MessageRepository messageRepository;
    private final MessageReceiptRepository receiptRepository;
    private final SimpMessagingTemplate messagingTemplate;

    /** Đếm số tin chưa đọc trong conversation cho user */
    public long getUnreadCount(UUID conversationId, UUID userId) {
        return messageRepository.countUnreadMessages(conversationId, userId, Message.MessageStatus.READ);
    }

    /**
     * Đánh dấu tất cả tin chưa đọc trong conversation là READ.
     * Upsert vào message_receipts.
     * Push WebSocket event tới /topic/messages/{conversationId}/read
     * để UI sender biết tin đã được đọc.
     *
     * @return số lượng message vừa được mark as read
     */
    @Transactional
    public int markAsRead(UUID conversationId, UUID userId) {
        List<Message> unread = messageRepository.findUnreadMessages(
                conversationId, userId, Message.MessageStatus.READ);

        for (Message msg : unread) {
            receiptRepository.findByMessageIdAndUserId(msg.getId(), userId)
                    .ifPresentOrElse(
                            receipt -> {
                                // Đã có receipt → update status
                                receipt.setStatus(Message.MessageStatus.READ);
                                receiptRepository.save(receipt);
                            },
                            () -> {
                                // Chưa có → tạo mới
                                receiptRepository.save(
                                        MessageReceipt.builder()
                                                .messageId(msg.getId())
                                                .userId(userId)
                                                .status(Message.MessageStatus.READ)
                                                .build());
                            });
        }

        int count = unread.size();
        if (count > 0) {
            // Push realtime: báo sender biết tin đã đọc
            messagingTemplate.convertAndSend(
                    "/topic/messages/" + conversationId + "/read",
                    new ReadStatusDto.ReadEventResponse(conversationId, userId, count));

            log.debug("Marked {} messages as read in conv={} by user={}", count, conversationId, userId);
        }

        return count;
    }
}
