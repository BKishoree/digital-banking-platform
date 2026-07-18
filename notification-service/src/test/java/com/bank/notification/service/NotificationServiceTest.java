package com.bank.notification.service;

import com.bank.notification.model.Notification;
import com.bank.notification.model.NotificationStatus;
import com.bank.notification.model.NotificationType;
import com.bank.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Notification Service Tests")
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Notification testNotification;

    @BeforeEach
    void setUp() {
        testNotification = Notification.builder()
                .id(UUID.randomUUID())
                .userId("user-123")
                .type(NotificationType.PAYMENT_RECEIVED)
                .title("Payment Received")
                .message("You have received $500")
                .status(NotificationStatus.UNREAD)
                .build();
    }

    @Nested
    @DisplayName("Send Notification")
    class SendNotification {

        @Test
        @DisplayName("Should send notification successfully")
        void shouldSendNotificationSuccessfully() {
            // Given
            when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

            // When
            Notification result = notificationService.sendNotification(
                    testNotification.getUserId(),
                    testNotification.getType(),
                    testNotification.getTitle(),
                    testNotification.getMessage()
            );

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(NotificationStatus.UNREAD);
            verify(notificationRepository, times(1)).save(any(Notification.class));
        }
    }

    @Nested
    @DisplayName("Get User Notifications")
    class GetUserNotifications {

        @Test
        @DisplayName("Should get user notifications")
        void shouldGetUserNotifications() {
            // Given
            when(notificationRepository.findByUserId("user-123")).thenReturn(List.of(testNotification));

            // When
            List<Notification> result = notificationService.getUserNotifications("user-123");

            // Then
            assertThat(result).isNotEmpty();
            assertThat(result).hasSize(1);
            verify(notificationRepository, times(1)).findByUserId("user-123");
        }

        @Test
        @DisplayName("Should return empty list when no notifications")
        void shouldReturnEmptyListWhenNoNotifications() {
            // Given
            when(notificationRepository.findByUserId("user-456")).thenReturn(List.of());

            // When
            List<Notification> result = notificationService.getUserNotifications("user-456");

            // Then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("Mark as Read")
    class MarkAsRead {

        @Test
        @DisplayName("Should mark notification as read")
        void shouldMarkNotificationAsRead() {
            // Given
            when(notificationRepository.findById(testNotification.getId())).thenReturn(Optional.of(testNotification));
            when(notificationRepository.save(any(Notification.class))).thenReturn(testNotification);

            // When
            notificationService.markAsRead(testNotification.getId());

            // Then
            assertThat(testNotification.getStatus()).isEqualTo(NotificationStatus.READ);
            verify(notificationRepository, times(1)).save(any(Notification.class));
        }

        @Test
        @DisplayName("Should throw exception when notification not found")
        void shouldThrowExceptionWhenNotificationNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(notificationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> notificationService.markAsRead(nonExistentId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Notification not found");
        }
    }

    @Nested
    @DisplayName("Mark All as Read")
    class MarkAllAsRead {

        @Test
        @DisplayName("Should mark all notifications as read")
        void shouldMarkAllNotificationsAsRead() {
            // Given
            Notification unreadNotification = Notification.builder()
                    .id(UUID.randomUUID())
                    .userId("user-123")
                    .status(NotificationStatus.UNREAD)
                    .build();
            when(notificationRepository.findByUserId("user-123")).thenReturn(List.of(unreadNotification));
            when(notificationRepository.save(any(Notification.class))).thenReturn(unreadNotification);

            // When
            notificationService.markAllAsRead("user-123");

            // Then
            verify(notificationRepository, times(1)).save(any(Notification.class));
        }
    }

    @Nested
    @DisplayName("Delete Notification")
    class DeleteNotification {

        @Test
        @DisplayName("Should delete notification successfully")
        void shouldDeleteNotificationSuccessfully() {
            // Given
            when(notificationRepository.findById(testNotification.getId())).thenReturn(Optional.of(testNotification));
            doNothing().when(notificationRepository).deleteById(testNotification.getId());

            // When
            notificationService.deleteNotification(testNotification.getId());

            // Then
            verify(notificationRepository, times(1)).deleteById(testNotification.getId());
        }

        @Test
        @DisplayName("Should throw exception when notification not found")
        void shouldThrowExceptionWhenNotificationNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            when(notificationRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> notificationService.deleteNotification(nonExistentId))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Notification not found");
        }
    }

    @Nested
    @DisplayName("Get Unread Count")
    class GetUnreadCount {

        @Test
        @DisplayName("Should get unread notification count")
        void shouldGetUnreadNotificationCount() {
            // Given
            Notification unread1 = Notification.builder().status(NotificationStatus.UNREAD).build();
            Notification unread2 = Notification.builder().status(NotificationStatus.UNREAD).build();
            when(notificationRepository.findByUserId("user-123")).thenReturn(List.of(unread1, unread2));

            // When
            long result = notificationService.getUnreadCount("user-123");

            // Then
            assertThat(result).isEqualTo(2);
        }
    }
}
