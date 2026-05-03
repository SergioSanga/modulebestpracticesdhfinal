package com.booking.notification.controller;

import com.booking.notification.model.Notification;
import com.booking.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/notify")
    public ResponseEntity<Map<String, String>> notifyUser(@RequestBody Map<String, Object> data) {
        Long userId = Long.valueOf(data.get("userId").toString());
        Long bookingId = data.get("bookingId") != null ? Long.valueOf(data.get("bookingId").toString()) : null;
        String type = (String) data.get("type");
        String message = (String) data.getOrDefault("message", "Notification");

        notificationService.sendNotification(userId, bookingId, type, message);
        
        return ResponseEntity.ok(Map.of("status", "processing"));
    }

    @GetMapping
    public List<Notification> listNotifications(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return notificationService.findByUserId(userId);
        }
        return notificationService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Notification> getNotification(@PathVariable Long id) {
        return notificationService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
