package com.expensetracker.service;

import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // CREATE USER
    public User save(User user) {

        // Encode password always
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Default role
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }

        return userRepository.save(user);
    }

    // FIND USER BY USERNAME
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    // FIND USER BY EMAIL
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // CHECK IF USER EXISTS
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    // CHECK IF EMAIL EXISTS
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    // UPDATE PASSWORD
    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // 🔥 GET LOGGED-IN USER (CRITICAL)
    public User getLoggedUser() {
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        if (username == null) return null;

        return userRepository.findByUsername(username);
    }
}
