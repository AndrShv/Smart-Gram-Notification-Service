package com.example.project.services;

import com.example.project.client.AuthClient;
import com.example.project.dto.UserResponseDTO;
import com.example.project.entity.Notification;
import com.example.project.exceptions.UnauthorizedException;
import com.example.project.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private AuthClient authClient;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    // =========================================================
    // getCurrentUserNotifications
    // =========================================================

    @Test
    void getCurrentUserNotifications_success() {
        UUID userId = UUID.randomUUID();
        mockCurrentUser(userId);

        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of(new Notification(), new Notification()));

        List<Notification> result = notificationService.getCurrentUserNotifications();

        assertEquals(2, result.size());
        verify(notificationRepository).findByRecipientIdOrderByCreatedAtDesc(userId);
    }

    @Test
    void getCurrentUserNotifications_returnsEmpty() {
        UUID userId = UUID.randomUUID();
        mockCurrentUser(userId);

        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId))
                .thenReturn(List.of());

        List<Notification> result = notificationService.getCurrentUserNotifications();

        assertTrue(result.isEmpty());
    }

    @Test
    void getCurrentUserNotifications_nullUser_throws() {
        when(authClient.getCurrentUser()).thenReturn(null);

        assertThrows(UnauthorizedException.class,
                () -> notificationService.getCurrentUserNotifications());
    }

    @Test
    void getCurrentUserNotifications_nullUserId_throws() {
        when(authClient.getCurrentUser())
                .thenReturn(UserResponseDTO.builder().id(null).build());

        assertThrows(UnauthorizedException.class,
                () -> notificationService.getCurrentUserNotifications());
    }

    @Test
    void getCurrentUserNotifications_invalidUUID_throws() {
        when(authClient.getCurrentUser())
                .thenReturn(UserResponseDTO.builder().id("not-a-uuid").build());

        assertThrows(UnauthorizedException.class,
                () -> notificationService.getCurrentUserNotifications());
    }

    // =========================================================
    // getUnreadNotifications
    // =========================================================

    @Test
    void getUnreadNotifications_success() {
        UUID userId = UUID.randomUUID();
        mockCurrentUser(userId);

        when(notificationRepository.findByRecipientIdAndReadFalse(userId))
                .thenReturn(List.of(new Notification()));

        List<Notification> result = notificationService.getUnreadNotifications();

        assertEquals(1, result.size());
    }

    @Test
    void getUnreadNotifications_emptyList() {
        UUID userId = UUID.randomUUID();
        mockCurrentUser(userId);

        when(notificationRepository.findByRecipientIdAndReadFalse(userId))
                .thenReturn(List.of());

        assertTrue(notificationService.getUnreadNotifications().isEmpty());
    }

    // =========================================================
    // countUnread
    // =========================================================

    @Test
    void countUnread_returnsCount() {
        UUID userId = UUID.randomUUID();
        mockCurrentUser(userId);

        when(notificationRepository.countByRecipientIdAndReadFalse(userId)).thenReturn(5L);

        assertEquals(5L, notificationService.countUnread());
    }

    @Test
    void countUnread_returnsZero() {
        UUID userId = UUID.randomUUID();
        mockCurrentUser(userId);

        when(notificationRepository.countByRecipientIdAndReadFalse(userId)).thenReturn(0L);

        assertEquals(0L, notificationService.countUnread());
    }

    // =========================================================
    // getById
    // =========================================================

    @Test
    void getById_found() {
        UUID id = UUID.randomUUID();
        Notification notification = Notification.builder().id(id).build();

        when(notificationRepository.findById(id)).thenReturn(Optional.of(notification));

        Notification result = notificationService.getById(id);

        assertEquals(id, result.getId());
    }

    @Test
    void getById_notFound_throws() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> notificationService.getById(id));
    }

    @Test
    void getById_repositoryThrows() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.findById(id))
                .thenThrow(new RuntimeException("DB failure"));

        assertThrows(RuntimeException.class,
                () -> notificationService.getById(id));
    }

    // =========================================================
    // markAsRead
    // =========================================================

    @Test
    void markAsRead_success() {
        UUID id = UUID.randomUUID();
        Notification notification = Notification.builder().id(id).read(false).build();

        when(notificationRepository.findById(id)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(notification)).thenReturn(notification);

        Notification result = notificationService.markAsRead(id);

        assertTrue(result.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    void markAsRead_notFound_throws() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> notificationService.markAsRead(id));

        verify(notificationRepository, never()).save(any());
    }

    // =========================================================
    // markAllAsRead
    // =========================================================

    @Test
    void markAllAsRead_success() {
        UUID userId = UUID.randomUUID();
        mockCurrentUser(userId);

        Notification n1 = Notification.builder().read(false).build();
        Notification n2 = Notification.builder().read(false).build();

        when(notificationRepository.findByRecipientIdAndReadFalse(userId))
                .thenReturn(List.of(n1, n2));

        notificationService.markAllAsRead();

        assertTrue(n1.isRead());
        assertTrue(n2.isRead());
        verify(notificationRepository).saveAll(List.of(n1, n2));
    }

    @Test
    void markAllAsRead_nothingToMark() {
        UUID userId = UUID.randomUUID();
        mockCurrentUser(userId);

        when(notificationRepository.findByRecipientIdAndReadFalse(userId))
                .thenReturn(List.of());

        notificationService.markAllAsRead();

        verify(notificationRepository).saveAll(List.of());
    }

    // =========================================================
    // deleteById
    // =========================================================

    @Test
    void deleteById_success() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.existsById(id)).thenReturn(true);
        doNothing().when(notificationRepository).deleteById(id);

        notificationService.deleteById(id);

        verify(notificationRepository).existsById(id);
        verify(notificationRepository).deleteById(id);
    }

    @Test
    void deleteById_notFound_throws() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.existsById(id)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> notificationService.deleteById(id));

        verify(notificationRepository, never()).deleteById(any());
    }

    @Test
    void deleteById_repositoryThrows() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.existsById(id)).thenReturn(true);
        doThrow(new RuntimeException("DB error"))
                .when(notificationRepository).deleteById(id);

        assertThrows(RuntimeException.class,
                () -> notificationService.deleteById(id));
    }

    @Test
    void deleteById_calledOnce() {
        UUID id = UUID.randomUUID();

        when(notificationRepository.existsById(id)).thenReturn(true);

        notificationService.deleteById(id);

        verify(notificationRepository, times(1)).deleteById(id);
    }

    // =========================================================
    // helpers
    // =========================================================

    private void mockCurrentUser(UUID userId) {
        when(authClient.getCurrentUser())
                .thenReturn(UserResponseDTO.builder().id(userId.toString()).build());
    }
}