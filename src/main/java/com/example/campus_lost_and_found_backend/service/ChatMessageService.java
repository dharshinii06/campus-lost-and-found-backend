package com.example.campus_lost_and_found_backend.service;

import com.example.campus_lost_and_found_backend.model.ChatMessage;
import com.example.campus_lost_and_found_backend.model.Claim;
import com.example.campus_lost_and_found_backend.repository.ChatMessageRepository;
import com.example.campus_lost_and_found_backend.repository.ClaimRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatMessageService {

    private final ChatMessageRepository chatRepo;
    private final ClaimRepository claimRepo;

    public ChatMessageService(ChatMessageRepository chatRepo, ClaimRepository claimRepo) {
        this.chatRepo = chatRepo;
        this.claimRepo = claimRepo;
    }

    public ChatMessage saveMessage(Long claimId, String sender, String receiver, String content) {
        Claim claim = claimRepo.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        ChatMessage msg = new ChatMessage();
        msg.setClaim(claim);
        msg.setSenderEmail(sender);
        msg.setReceiverEmail(receiver);
        msg.setContent(content);

        return chatRepo.save(msg);
    }

    public List<ChatMessage> getMessagesForClaim(Long claimId) {
        Claim claim = claimRepo.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found"));

        return chatRepo.findByClaimOrderBySentAtAsc(claim);
    }
}