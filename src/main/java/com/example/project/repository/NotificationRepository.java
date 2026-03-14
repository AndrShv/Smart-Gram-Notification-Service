package com.example.project.repository;

import com.example.project.entity.Notification;
import com.example.project.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;



@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findByRecipientIdOrderByCreatedAtDesc(UUID recipientId);

    List<Notification> findByRecipientIdAndReadFalse(UUID recipientId);

    List<Notification> findByEntityIdAndType(String entityId, NotificationType type);

    long countByRecipientIdAndReadFalse(UUID recipientId);
}
