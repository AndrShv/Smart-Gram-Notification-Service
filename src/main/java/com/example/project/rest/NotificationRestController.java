package com.example.project.rest;

import com.example.project.dto.CreateNotificationRequest;
import com.example.project.dto.NotificationDTO;
import com.example.project.entity.Notification;
import com.example.project.mappers.NotificationMapper;
import com.example.project.services.NotificationServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationRestController {

    private final NotificationServiceImpl notificationService;
    private final NotificationMapper notificationMapper;

    @PostMapping("/test")
    public ResponseEntity<NotificationDTO> createTest() {
        Notification notification = notificationService.createForCurrentUser();
        return ResponseEntity.status(201).body(notificationMapper.toDto(notification));
    }
    @GetMapping("/my")
    public ResponseEntity<List<NotificationDTO>> myNotifications() {
        List<Notification> list = notificationService.getCurrentUserNotifications();
        return ResponseEntity.ok(list.stream().map(notificationMapper::toDto).toList());
    }

    @GetMapping("/my/unread")
    public ResponseEntity<List<NotificationDTO>> unread() {
        return ResponseEntity.ok(
                notificationService.getUnreadNotifications()
                        .stream().map(notificationMapper::toDto).toList()
        );
    }
    @GetMapping("/my/unread/count")
    public ResponseEntity<Long> unreadCount() {
        return ResponseEntity.ok(notificationService.countUnread());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(
                notificationMapper.toDto(notificationService.getById(id))
        );
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationDTO> markAsRead(@PathVariable UUID id) {
        return ResponseEntity.ok(
                notificationMapper.toDto(notificationService.markAsRead(id))
        );
    }

    @PatchMapping("/my/read-all")
    public ResponseEntity<Void> markAllAsRead() {
        notificationService.markAllAsRead();
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        notificationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}