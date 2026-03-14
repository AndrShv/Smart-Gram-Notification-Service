package com.example.project.interfaces;

import com.example.project.entity.Notification;

import java.util.List;
import java.util.UUID;

public interface NotificationCrudService {

    void saveBatchInternal(List<Notification> notifications);

    Notification getNotificationById(UUID id);

    void deleteNotificationById(UUID id);

    List<Notification> getCurrentUserNotifications();

}