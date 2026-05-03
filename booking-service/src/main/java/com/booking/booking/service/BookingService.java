package com.booking.booking.service;

import com.booking.booking.model.Booking;
import com.booking.booking.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RestTemplate restTemplate;

    // URLs de servicios (En producción usaríamos Eureka o Config Server)
    private static final String USER_SERVICE_URL = "http://user-service:8080/users/";
    private static final String INVENTORY_SERVICE_URL = "http://inventory-service:8080/rooms/";
    private static final String NOTIFICATION_SERVICE_URL = "http://notification-service:8080/notify";

    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    public List<Booking> findByUserId(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    public Booking createBooking(Booking booking) {
        // Validar usuario
        ResponseEntity<Map> userResp = restTemplate.getForEntity(USER_SERVICE_URL + booking.getUserId(), Map.class);
        if (!userResp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("User not found");
        }

        // Validar disponibilidad en Inventario
        String availabilityUrl = INVENTORY_SERVICE_URL + booking.getRoomId() + "/availability?checkIn=" + booking.getCheckIn() + "&checkOut=" + booking.getCheckOut();
        ResponseEntity<Map> invResp = restTemplate.getForEntity(availabilityUrl, Map.class);
        if (!invResp.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Room not available");
        }

        booking.setStatus("confirmed");
        Booking saved = bookingRepository.save(booking);

        // Notificar
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("userId", saved.getUserId());
            notification.put("bookingId", saved.getId());
            notification.put("type", "booking_confirmed");
            restTemplate.postForEntity(NOTIFICATION_SERVICE_URL, notification, Map.class);
        } catch (Exception e) {
            // Log error but don't fail booking
        }

        return saved;
    }

    public Booking cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id).orElseThrow(() -> new RuntimeException("Booking not found"));
        booking.setStatus("cancelled");
        Booking updated = bookingRepository.save(booking);

        // Notificar cancelación
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("userId", updated.getUserId());
            notification.put("bookingId", id);
            notification.put("type", "booking_cancelled");
            restTemplate.postForEntity(NOTIFICATION_SERVICE_URL, notification, Map.class);
        } catch (Exception e) {}

        return updated;
    }
}
