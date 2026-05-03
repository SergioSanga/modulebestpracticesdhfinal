package com.booking.user.service;

import com.booking.user.model.User;
import com.booking.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User save(User user) {
        // TODO: Implementar BCrypt para contraseñas en lugar de MD5
        return userRepository.save(user);
    }

    public List<User> searchByNameOrEmail(String query) {
        // Evitamos SQL Injection usando Spring Data JPA
        return userRepository.findByNameContainingOrEmailContaining(query, query);
    }
}
