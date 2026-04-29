package com.Franchise.Franchise.controller;

import com.Franchise.Franchise.dto.ApiResponseDTO;
import com.Franchise.Franchise.dto.NotificationDTO;
import com.Franchise.Franchise.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@CrossOrigin(origins = "*")
@Slf4j
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public ResponseEntity<ApiResponseDTO<Page<NotificationDTO>>> getNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationDTO> notifications = notificationService.getNotifications(authentication.getName(), pageable);
        return ResponseEntity.ok(ApiResponseDTO.success("Notifications fetched successfully", notifications));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponseDTO<Map<String, Long>>> getUnreadCount(Authentication authentication) {
        Long unreadCount = notificationService.getUnreadCount(authentication.getName());
        return ResponseEntity.ok(ApiResponseDTO.success("Unread count fetched successfully", Map.of("count", unreadCount)));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponseDTO<NotificationDTO>> markAsRead(
            @PathVariable Long id,
            Authentication authentication) {
        NotificationDTO notification = notificationService.markAsRead(id, authentication.getName());
        return ResponseEntity.ok(ApiResponseDTO.success("Notification marked as read", notification));
    }

    @PutMapping("/read-all")
    public ResponseEntity<ApiResponseDTO<?>> markAllAsRead(Authentication authentication) {
        notificationService.markAllAsRead(authentication.getName());
        return ResponseEntity.ok(ApiResponseDTO.success("All notifications marked as read", null));
    }
}
