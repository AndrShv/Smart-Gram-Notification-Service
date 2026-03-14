package com.example.project.mappers;

import com.example.project.dto.NotificationDTO;
import com.example.project.entity.Notification;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    NotificationDTO toDto(Notification notification);

    Notification toEntity(NotificationDTO dto);


    List<NotificationDTO> toDtoList(List<Notification> list);

    List<Notification> toEntityList(List<NotificationDTO> list);
}
