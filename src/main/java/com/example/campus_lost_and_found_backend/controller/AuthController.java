package com.example.campus_lost_and_found_backend.controller;

import com.example.campus_lost_and_found_backend.model.User;
import com.example.campus_lost_and_found_backend.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository users) {
        this.users = users;
    }

    // 🟢 Signup (Gmail-only mode for testing)
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {
        // ✅ Restrict to Gmail accounts only
        if (!user.getEmail().toLowerCase().endsWith("@gmail.com")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Only Gmail accounts are allowed for testing."));
        }

        if (users.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already registered."));
        }

        // ✅ Encrypt password before saving
        user.setPassword(encoder.encode(user.getPassword()));

        // ✅ Default role is already set in User.java ("USER")
        users.save(user);
        return ResponseEntity.ok(Map.of("message", "Signup successful! Use your Gmail ID to log in."));
    }

    // 🔵 Login (Gmail-only mode for testing)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        // ✅ Restrict login to Gmail only
        if (!email.toLowerCase().endsWith("@gmail.com")) {
            return ResponseEntity.status(401).body(Map.of("error", "Only Gmail logins are allowed for testing."));
        }

        User user = users.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ✅ Validate encoded password
        if (!encoder.matches(password, user.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid Gmail credentials."));
        }

        // ✅ Return token + user details + role
        Map<String, Object> response = new HashMap<>();
        response.put("token", "mock-jwt-token");
        response.put("user", Map.of(
                "email", user.getEmail(),
                "name", user.getName(),
                "role", user.getRole()
        ));

        return ResponseEntity.ok(response);
    }
}