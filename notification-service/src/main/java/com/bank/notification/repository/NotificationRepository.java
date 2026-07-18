package com.bank.notification.repository;

import com.bank.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findByRecipientId(String recipientId);

    List<Notification> findByRecipientIdAndStatus(String recipientId, String status);
}
