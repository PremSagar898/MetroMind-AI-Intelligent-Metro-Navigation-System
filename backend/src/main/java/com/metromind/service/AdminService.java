package com.metromind.service;

import com.metromind.model.*;
import com.metromind.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final AdminLogRepository adminLogRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public void log(Long adminId, String action, String entity, Integer targetId, String details) {
        userRepository.findById(adminId).ifPresent(admin ->
            adminLogRepository.save(AdminLog.builder()
                    .admin(admin).action(action)
                    .targetEntity(entity).targetId(targetId)
                    .details(details).build()));
    }

    public List<AdminLog> getRecentLogs() {
        return adminLogRepository.findAllByOrderByPerformedAtDesc(PageRequest.of(0, 50));
    }

    public void broadcastNotification(String title, String message, Notification.NotificationType type) {
        List<User> users = userRepository.findAll();
        users.forEach(u -> notificationRepository.save(Notification.builder()
                .user(u).type(type).title(title).message(message).build()));
    }
}
