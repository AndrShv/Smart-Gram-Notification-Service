package com.example.project.services;

import com.example.project.client.AuthClient;
import com.example.project.dto.UserResponseDTO;
import com.example.project.entity.Notification;
import com.example.project.enums.NotificationType;
import com.example.project.exceptions.UnauthorizedException;
import com.example.project.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl {

    private final NotificationRepository notificationRepository;
    private final AuthClient authClient;


    @Transactional
    public Notification createForCurrentUser() {
        UUID userId = resolveCurrentUserId();

        Notification notification = Notification.builder()
                .recipientId(userId)
                .actorId(userId)
                .entityId(UUID.randomUUID().toString())
                .type(NotificationType.POST_LIKED)
                .username("k6_test")
                .message("Stress test notification")
                .read(false)
                .createdAt(LocalDateTime.now())
                .build();

        return notificationRepository.save(notification);
    }

    public List<Notification> getCurrentUserNotifications() {
        UUID userId = resolveCurrentUserId();
        log.info("Получение уведомлений для пользователя {}", userId);
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId);
    }

    public List<Notification> getUnreadNotifications() {
        UUID userId = resolveCurrentUserId();
        return notificationRepository.findByRecipientIdAndReadFalse(userId);
    }

    public long countUnread() {
        UUID userId = resolveCurrentUserId();
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    public Notification getById(UUID id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found: " + id));
    }

    @Transactional
    public Notification markAsRead(UUID id) {
        Notification n = getById(id);
        n.setRead(true);
        return notificationRepository.save(n);
    }

    @Transactional
    public void markAllAsRead() {
        UUID userId = resolveCurrentUserId();
        List<Notification> unread = notificationRepository.findByRecipientIdAndReadFalse(userId);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        log.info("Помечено прочитанными {} уведомлений для {}", unread.size(), userId);
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!notificationRepository.existsById(id)) {
            throw new RuntimeException("Notification not found: " + id);
        }
        notificationRepository.deleteById(id);
        log.info("Уведомление {} удалено", id);
    }

    // ── helpers ───────────────────────────────────────────

    private UUID resolveCurrentUserId() {
        UserResponseDTO currentUser = authClient.getCurrentUser();
        if (currentUser == null || currentUser.getId() == null) {
            throw new UnauthorizedException("Не удалось определить пользователя");
        }
        try {
            return UUID.fromString(currentUser.getId());
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Некорректный ID пользователя");
        }
    }
}