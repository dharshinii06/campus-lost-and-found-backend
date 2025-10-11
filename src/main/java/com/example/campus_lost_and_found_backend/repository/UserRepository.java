package com.example.campus_lost_and_found_backend.repository;

import com.example.campus_lost_and_found_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}