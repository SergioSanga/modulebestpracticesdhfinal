package com.booking.notification.service;

import com.booking.notification.model.Notification;
import com.booking.notification.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private RestTemplate restTemplate;

    private static final String USER_SERVICE_URL = "http://user-service:8080/users/";

    public List<Notification> findAll() {
        return notificationRepository.findAll();
    }

    public List<Notification> findByUserId(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    public Optional<Notification> findById(Long id) {
        return notificationRepository.findById(id);
    }

    @Async
    public void sendNotification(Long userId, Long bookingId, String type, String message) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setBookingId(bookingId);
        n.setType(type);
        n.setMessage(message);
        n.setStatus("pending");

        try {
            // Obtener email del usuario
            Map user = restTemplate.getForObject(USER_SERVICE_URL + userId, Map.class);
            String email = (user != null) ? (String) user.get("email") : null;

            // Simulación de envío de email
            // En un caso real aquí llamaríamos a un servicio de correo o AWS SES
            boolean sent = (email != null); 
            
            n.setStatus(sent ? "sent" : "failed");
            n.setAttempts(1);
        } catch (Exception e) {
            n.setStatus("failed");
            n.setAttempts(1);
        }

        notificationRepository.save(n);
    }
}
