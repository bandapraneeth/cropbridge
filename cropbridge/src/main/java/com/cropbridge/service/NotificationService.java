package com.cropbridge.service;

import com.cropbridge.entity.Notification;
import com.cropbridge.entity.User;
import com.cropbridge.repository.NotificationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public List<Notification> forUser(User user, int limit) {
        return notificationRepository.findForUser(user, PageRequest.of(0, limit));
    }

    public List<Notification> recentBroadcasts() {
        return notificationRepository.findTop20ByOrderByCreatedAtDesc();
    }

    @Transactional
    public Notification broadcast(String title, String message, String type) {
        Notification n = new Notification();
        n.setTitle(title.length() > 150 ? title.substring(0, 150) : title);
        n.setMessage(message.length() > 500 ? message.substring(0, 500) : message);
        n.setType(type);
        return notificationRepository.save(n);
    }

    /** A notification only one user sees. */
    @Transactional
    public Notification notifyUser(User user, String title, String message, String type) {
        Notification n = new Notification();
        n.setTitle(title.length() > 150 ? title.substring(0, 150) : title);
        n.setMessage(message.length() > 500 ? message.substring(0, 500) : message);
        n.setType(type);
        n.setTargetUser(user);
        return notificationRepository.save(n);
    }
}
