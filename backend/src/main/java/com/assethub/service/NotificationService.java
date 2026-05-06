package com.assethub.service;

import com.assethub.domain.model.Notification;
import com.assethub.domain.model.User;
import com.assethub.dto.NotificationDtos;
import com.assethub.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public void notifyUser(User user, String title, String content) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setContent(content);
        notificationRepository.save(notification);
        messagingTemplate.convertAndSendToUser(user.getUsername(), "/queue/notifications",
                new NotificationDtos.NotificationResponse(notification.getId(), title, content, false, notification.getCreatedAt()));
    }

    public List<NotificationDtos.NotificationResponse> myNotifications(User user) {
        return notificationRepository.findTop20ByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(n -> new NotificationDtos.NotificationResponse(n.getId(), n.getTitle(), n.getContent(), n.getRead(), n.getCreatedAt()))
                .toList();
    }

    public NotificationDtos.UnreadCountResponse unreadCount(User user) {
        return new NotificationDtos.UnreadCountResponse(notificationRepository.countByUserAndReadFalse(user));
    }

    @Transactional
    public void markAllRead(User user) {
        List<Notification> unreadNotifications = notificationRepository.findByUserAndReadFalse(user);
        unreadNotifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(unreadNotifications);
    }
}
