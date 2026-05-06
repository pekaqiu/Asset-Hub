package com.assethub.controller;

import com.assethub.common.ApiResponse;
import com.assethub.dto.NotificationDtos;
import com.assethub.service.CurrentUserService;
import com.assethub.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public ApiResponse<List<NotificationDtos.NotificationResponse>> notifications() {
        return ApiResponse.ok(notificationService.myNotifications(currentUserService.requireCurrentUser()));
    }

    @GetMapping("/unread-count")
    public ApiResponse<NotificationDtos.UnreadCountResponse> unreadCount() {
        return ApiResponse.ok(notificationService.unreadCount(currentUserService.requireCurrentUser()));
    }

    @PostMapping("/read-all")
    public ApiResponse<Void> markAllRead() {
        notificationService.markAllRead(currentUserService.requireCurrentUser());
        return ApiResponse.okMessage("通知已全部标记为已读");
    }
}
