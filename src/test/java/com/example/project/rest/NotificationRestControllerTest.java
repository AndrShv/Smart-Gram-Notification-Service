package com.example.project.rest;

import com.example.project.dto.NotificationDTO;
import com.example.project.entity.Notification;
import com.example.project.filters.JwtFilter;
import com.example.project.mappers.NotificationMapper;
import com.example.project.services.NotificationServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = NotificationRestController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtFilter.class
        )
)
@WithMockUser(username = "john", roles = "USER")
class NotificationRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotificationServiceImpl notificationService;

    @MockBean
    private NotificationMapper notificationMapper;

    @TestConfiguration
    @EnableMethodSecurity
    static class TestSecurityConfig {
        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
            http.csrf(csrf -> csrf.disable())
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }
    }

    // =========================
    // GET /api/notifications/my
    // =========================

    @Test
    void myNotifications_success() throws Exception {
        UUID id = UUID.randomUUID();
        Notification entity = new Notification();
        NotificationDTO dto = NotificationDTO.builder().id(id).build();

        when(notificationService.getCurrentUserNotifications()).thenReturn(List.of(entity));
        when(notificationMapper.toDto(entity)).thenReturn(dto);

        mockMvc.perform(get("/api/notifications/my"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()));
    }

    @Test
    void myNotifications_emptyList() throws Exception {
        when(notificationService.getCurrentUserNotifications()).thenReturn(List.of());

        mockMvc.perform(get("/api/notifications/my"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void myNotifications_serviceThrows() throws Exception {
        when(notificationService.getCurrentUserNotifications())
                .thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(get("/api/notifications/my"))
                .andExpect(status().isInternalServerError());
    }

    // ==============================
    // GET /api/notifications/my/unread
    // ==============================

    @Test
    void unread_success() throws Exception {
        UUID id = UUID.randomUUID();
        Notification entity = new Notification();
        NotificationDTO dto = NotificationDTO.builder().id(id).read(false).build();

        when(notificationService.getUnreadNotifications()).thenReturn(List.of(entity));
        when(notificationMapper.toDto(entity)).thenReturn(dto);

        mockMvc.perform(get("/api/notifications/my/unread"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()));
    }

    @Test
    void unread_emptyList() throws Exception {
        when(notificationService.getUnreadNotifications()).thenReturn(List.of());

        mockMvc.perform(get("/api/notifications/my/unread"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    // ==============================
    // GET /api/notifications/my/unread/count
    // ==============================

    @Test
    void unreadCount_returnsNumber() throws Exception {
        when(notificationService.countUnread()).thenReturn(3L);

        mockMvc.perform(get("/api/notifications/my/unread/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("3"));
    }

    @Test
    void unreadCount_returnsZero() throws Exception {
        when(notificationService.countUnread()).thenReturn(0L);

        mockMvc.perform(get("/api/notifications/my/unread/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("0"));
    }

    // =========================
    // GET /api/notifications/{id}
    // =========================

    @Test
    void getById_success() throws Exception {
        UUID id = UUID.randomUUID();
        Notification entity = new Notification();
        NotificationDTO dto = NotificationDTO.builder().id(id).build();

        when(notificationService.getById(id)).thenReturn(entity);
        when(notificationMapper.toDto(entity)).thenReturn(dto);

        mockMvc.perform(get("/api/notifications/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void getById_notFound() throws Exception {
        UUID id = UUID.randomUUID();

        when(notificationService.getById(id)).thenThrow(new RuntimeException("Not found"));

        mockMvc.perform(get("/api/notifications/" + id))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void getById_invalidUUID() throws Exception {
        mockMvc.perform(get("/api/notifications/not-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getById_mapperCalled() throws Exception {
        UUID id = UUID.randomUUID();
        Notification entity = new Notification();
        NotificationDTO dto = new NotificationDTO();

        when(notificationService.getById(id)).thenReturn(entity);
        when(notificationMapper.toDto(entity)).thenReturn(dto);

        mockMvc.perform(get("/api/notifications/" + id))
                .andExpect(status().isOk());

        verify(notificationMapper).toDto(entity);
    }

    // ==============================
    // PATCH /api/notifications/{id}/read
    // ==============================

    @Test
    void markAsRead_success() throws Exception {
        UUID id = UUID.randomUUID();
        Notification entity = Notification.builder().id(id).read(true).build();
        NotificationDTO dto = NotificationDTO.builder().id(id).read(true).build();

        when(notificationService.markAsRead(id)).thenReturn(entity);
        when(notificationMapper.toDto(entity)).thenReturn(dto);

        mockMvc.perform(patch("/api/notifications/" + id + "/read"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));
    }

    @Test
    void markAsRead_notFound() throws Exception {
        UUID id = UUID.randomUUID();

        when(notificationService.markAsRead(id)).thenThrow(new RuntimeException("Not found"));

        mockMvc.perform(patch("/api/notifications/" + id + "/read"))
                .andExpect(status().isInternalServerError());
    }

    // ==============================
    // PATCH /api/notifications/my/read-all
    // ==============================

    @Test
    void markAllAsRead_success() throws Exception {
        doNothing().when(notificationService).markAllAsRead();

        mockMvc.perform(patch("/api/notifications/my/read-all"))
                .andExpect(status().isNoContent());

        verify(notificationService).markAllAsRead();
    }

    @Test
    void markAllAsRead_serviceThrows() throws Exception {
        doThrow(new RuntimeException("error")).when(notificationService).markAllAsRead();

        mockMvc.perform(patch("/api/notifications/my/read-all"))
                .andExpect(status().isInternalServerError());
    }

    // =========================
    // DELETE /api/notifications/{id}
    // =========================

    @Test
    void delete_success() throws Exception {
        UUID id = UUID.randomUUID();

        doNothing().when(notificationService).deleteById(id);

        mockMvc.perform(delete("/api/notifications/" + id))
                .andExpect(status().isNoContent());

        verify(notificationService).deleteById(id);
    }

    @Test
    void delete_notFound() throws Exception {
        UUID id = UUID.randomUUID();

        doThrow(new RuntimeException("Not found")).when(notificationService).deleteById(id);

        mockMvc.perform(delete("/api/notifications/" + id))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void delete_invalidUUID() throws Exception {
        mockMvc.perform(delete("/api/notifications/invalid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete_calledOnce() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/notifications/" + id))
                .andExpect(status().isNoContent());

        verify(notificationService, times(1)).deleteById(id);
    }
}