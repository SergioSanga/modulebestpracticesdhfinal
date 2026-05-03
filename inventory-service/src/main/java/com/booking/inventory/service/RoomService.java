package com.booking.inventory.service;

import com.booking.inventory.model.Room;
import com.booking.inventory.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Room> findAllActive() {
        return roomRepository.findByIsActiveTrue();
    }

    public Optional<Room> findById(Long id) {
        return roomRepository.findById(id);
    }

    public Room save(Room room) {
        return roomRepository.save(room);
    }

    public boolean isAvailable(Long roomId, String checkIn, String checkOut) {
        // Corregido: Usar consulta parametrizada para evitar SQL Injection
        String sql = "SELECT COUNT(*) FROM bookings WHERE room_id = ? AND status = 'confirmed' " +
                     "AND check_in < ? AND check_out > ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, roomId, checkOut, checkIn);
        return count != null && count == 0;
    }
}
