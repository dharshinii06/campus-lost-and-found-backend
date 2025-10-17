package com.example.campus_lost_and_found_backend.controller;

import com.example.campus_lost_and_found_backend.model.Claim;
import com.example.campus_lost_and_found_backend.service.ClaimService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/claims")
@CrossOrigin(origins = "*")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping("/make")
    public Claim makeClaim(@RequestBody Map<String, String> req) {
        Long itemId = Long.parseLong(req.get("itemId"));
        String email = req.get("email");
        String desc = req.get("description");
        return claimService.makeClaim(itemId, email, desc);
    }

    @GetMapping("/item/{itemId}")
    public List<Claim> getClaims(@PathVariable Long itemId) {
        return claimService.getClaimsForItem(itemId);
    }

    @PutMapping("/{claimId}/approve")
    public Claim approve(@PathVariable Long claimId) {
        return claimService.approveClaim(claimId);
    }

    @PutMapping("/{claimId}/reject")
    public Claim reject(@PathVariable Long claimId) {
        return claimService.rejectClaim(claimId);
    }

    // 🆕 Add this new route (to fetch all claims made by a specific user)
    @GetMapping("/user/{email}")
    public List<Claim> getClaimsByUser(@PathVariable String email) {
        return claimService.getClaimsByUser(email);
    }
}