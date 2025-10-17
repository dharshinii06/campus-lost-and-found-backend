package com.example.campus_lost_and_found_backend.service;

import com.example.campus_lost_and_found_backend.model.*;
import com.example.campus_lost_and_found_backend.repository.ClaimRepository;
import com.example.campus_lost_and_found_backend.repository.ItemRepository;
import com.example.campus_lost_and_found_backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClaimService {

    private final ClaimRepository claimRepo;
    private final ItemRepository itemRepo;
    private final UserRepository userRepo;

    public ClaimService(ClaimRepository claimRepo, ItemRepository itemRepo, UserRepository userRepo) {
        this.claimRepo = claimRepo;
        this.itemRepo = itemRepo;
        this.userRepo = userRepo;
    }

    public Claim makeClaim(Long itemId, String userEmail, String description) {
        Item item = itemRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        User claimant = userRepo.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Claim claim = new Claim();
        claim.setItem(item);
        claim.setClaimant(claimant);
        claim.setDescription(description);
        claim.setStatus(ClaimStatus.PENDING);

        return claimRepo.save(claim);
    }

    public List<Claim> getClaimsForItem(Long itemId) {
        Item item = itemRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        return claimRepo.findByItem(item);
    }

    public Claim approveClaim(Long claimId) {
        Claim claim = claimRepo.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        claim.setStatus(ClaimStatus.APPROVED);
        return claimRepo.save(claim);
    }

    public Claim rejectClaim(Long claimId) {
        Claim claim = claimRepo.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));
        claim.setStatus(ClaimStatus.REJECTED);
        return claimRepo.save(claim);
    }

    // ✅ new method for fetching all claims made by a specific user
    public List<Claim> getClaimsByUser(String email) {
        return claimRepo.findByClaimant_Email(email);
    }
}