package com.Franchise.Franchise.service;

import com.Franchise.Franchise.dto.NotificationDTO;
import com.Franchise.Franchise.entity.Notification;
import com.Franchise.Franchise.entity.NotificationType;
import com.Franchise.Franchise.entity.User;
import com.Franchise.Franchise.exception.ResourceNotFoundException;
import com.Franchise.Franchise.repository.NotificationRepository;
import com.Franchise.Franchise.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ModelMapper modelMapper;

    public void createNotification(User user, String message, NotificationType type) {
        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .type(type)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
        log.info("Notification created for user {} with type {}", user.getEmail(), type);
    }

    public Page<NotificationDTO> getNotifications(String userEmail, Pageable pageable) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable)
                .map(this::convertToDTO);
    }

    public Long getUnreadCount(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return notificationRepository.countByUserIdAndIsReadFalse(user.getId());
    }

    public NotificationDTO markAsRead(Long notificationId, String userEmail) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getEmail().equals(userEmail)) {
            throw new ResourceNotFoundException("Notification not found");
        }
        notification.setIsRead(true);
        return convertToDTO(notificationRepository.save(notification));
    }

    @Transactional
    public void markAllAsRead(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        notificationRepository.markAllAsRead(user.getId());
    }

    private NotificationDTO convertToDTO(Notification notification) {
        return modelMapper.map(notification, NotificationDTO.class);
    }
}
