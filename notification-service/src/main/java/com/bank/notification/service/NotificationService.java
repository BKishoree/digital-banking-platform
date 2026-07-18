package com.bank.notification.service;

import com.bank.notification.model.Notification;
import com.bank.notification.model.NotificationChannel;
import com.bank.notification.model.NotificationStatus;
import com.bank.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public Notification sendNotification(Notification notification) {
        notification.setStatus(NotificationStatus.PENDING);
        Notification saved = notificationRepository.save(notification);

        CompletableFuture.runAsync(() -> {
            try {
                if (notification.getChannel() == NotificationChannel.WEBSOCKET ||
                    notification.getChannel() == NotificationChannel.ALL) {
                    sendWebSocketNotification(notification);
                }
                if (notification.getChannel() == NotificationChannel.EMAIL ||
                    notification.getChannel() == NotificationChannel.ALL) {
                    sendEmailNotification(notification);
                }
                if (notification.getChannel() == NotificationChannel.SMS ||
                    notification.getChannel() == NotificationChannel.ALL) {
                    sendSmsNotification(notification);
                }

                saved.setStatus(NotificationStatus.DELIVERED);
                saved.setDeliveredAt(LocalDateTime.now());
            } catch (Exception e) {
                log.error("Failed to send notification", e);
                saved.setStatus(NotificationStatus.FAILED);
                saved.setFailedAt(LocalDateTime.now());
                saved.setErrorMessage(e.getMessage());
            }
            notificationRepository.save(saved);
        });

        return saved;
    }

    private void sendWebSocketNotification(Notification notification) {
        messagingTemplate.convertAndSendToUser(
                notification.getRecipientId(),
                "/queue/notifications",
                notification
        );
        log.info("WebSocket notification sent to: {}", notification.getRecipientId());
    }

    private void sendEmailNotification(Notification notification) {
        // Email implementation
        log.info("Email notification sent to: {}", notification.getRecipientId());
    }

    private void sendSmsNotification(Notification notification) {
        // SMS implementation
        log.info("SMS notification sent to: {}", notification.getRecipientId());
    }

    @Transactional(readOnly = true)
    public Notification getNotification(UUID id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
    }

    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(String userId) {
        return notificationRepository.findByRecipientId(userId);
    }
}
