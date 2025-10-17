package com.example.campus_lost_and_found_backend.repository;

import com.example.campus_lost_and_found_backend.model.ChatMessage;
import com.example.campus_lost_and_found_backend.model.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // 🟢 Chat between two users
    List<ChatMessage> findBySenderEmailAndReceiverEmailOrReceiverEmailAndSenderEmailOrderBySentAtAsc(
        String sender1, String receiver1, String sender2, String receiver2
    );

    // 🟣 Chat related to a specific claim
    List<ChatMessage> findByClaimOrderBySentAtAsc(Claim claim);
}