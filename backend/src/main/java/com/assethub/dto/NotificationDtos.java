package com.assethub.dto;

import java.time.LocalDateTime;

public class NotificationDtos {

    public record NotificationResponse(
            Long id,
            String title,
            String content,
            Boolean read,
            LocalDateTime createdAt
    ) {}

    public record UnreadCountResponse(long unreadCount) {}
}

