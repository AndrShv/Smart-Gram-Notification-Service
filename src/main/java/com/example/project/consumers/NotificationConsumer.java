package com.example.project.consumers;


import com.example.project.entity.Notification;
import com.example.project.event.NotificationMessage;
import com.example.project.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;


@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;

    @RabbitListener(queues = "notification.smart.gram.queue")
    public void consume(NotificationMessage msg) {
        log.info("Received notification → type={} entityId={} recipient={}",
                msg.getType(), msg.getEntityId(), msg.getRecipientId());

        try {
            Notification notification = Notification.builder()
                    .recipientId(UUID.fromString(msg.getRecipientId()))
                    .actorId(UUID.fromString(msg.getActorId()))
                    .entityId(msg.getEntityId())
                    .type(msg.getType())
                    .username(msg.getUsername())
                    .message(msg.getMessage())
                    .read(false)
                    .createdAt(msg.getCreatedAt())
                    .build();

            notificationRepository.save(notification);

            log.info("Notification saved → id={} type={}", notification.getId(), notification.getType());

        } catch (Exception e) {
            log.error("Failed to process notification: type={} error={}", msg.getType(), e.getMessage(), e);
        }
    }
}