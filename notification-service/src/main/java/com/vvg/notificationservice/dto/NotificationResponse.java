package com.vvg.notificationservice.dto;

import com.vvg.notificationservice.enums.NotificationStatus;
import com.vvg.notificationservice.enums.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(

        Long id,
        Long userId,
        String  title,
        String message,
        NotificationType type,
        NotificationStatus status,
        LocalDateTime createdAt,
        LocalDateTime readAt
) {
}