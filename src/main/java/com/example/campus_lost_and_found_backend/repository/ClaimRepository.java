package com.example.campus_lost_and_found_backend.repository;

import com.example.campus_lost_and_found_backend.model.Claim;
import com.example.campus_lost_and_found_backend.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByItem(Item item);
    List<Claim> findByClaimant_Email(String email); 
}