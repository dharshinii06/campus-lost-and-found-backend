package com.example.campus_lost_and_found_backend.controller;

import com.example.campus_lost_and_found_backend.model.User;
import com.example.campus_lost_and_found_backend.repository.UserRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class GoogleAuthController {

    private final UserRepository userRepository;
    private static final String CLIENT_ID = "1082821088673-lsjoqs72c4pvathj6sc2pbgo317kmrtm.apps.googleusercontent.com";

    public GoogleAuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody Map<String, String> body) {
        String token = body.get("token");

        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                    new NetHttpTransport(),
                    new JacksonFactory()
            ).setAudience(Collections.singletonList(CLIENT_ID)).build();

            GoogleIdToken idToken = verifier.verify(token);
            if (idToken != null) {
                GoogleIdToken.Payload payload = idToken.getPayload();

                String email = payload.getEmail();
                String name = (String) payload.get("name");

                // Find or create user
                User user = userRepository.findByEmail(email).orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setName(name);
                    newUser.setPassword("google_oauth"); // placeholder
                    return userRepository.save(newUser);
                });

                return ResponseEntity.ok(Map.of(
                        "token", "google-jwt-token",
                        "user", Map.of(
                                "email", user.getEmail(),
                                "name", user.getName(),
                                "role", user.getRole()
                        )
                ));
            } else {
                return ResponseEntity.status(401).body(Map.of("error", "Invalid Google token"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(401).body(Map.of("error", "Google authentication failed"));
        }
    }
}