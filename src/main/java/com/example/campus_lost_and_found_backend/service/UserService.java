package com.example.campus_lost_and_found_backend.service;

import com.example.campus_lost_and_found_backend.model.User;
import com.example.campus_lost_and_found_backend.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository users) {
        this.users = users;
    }

    public User register(String name, String email, String password) {
        if (users.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(encoder.encode(password));
        return users.save(u);
    }

    public boolean login(String email, String password) {
        User u = users.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return encoder.matches(password, u.getPassword());
    }
}