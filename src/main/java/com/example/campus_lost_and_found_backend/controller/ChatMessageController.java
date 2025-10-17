package com.example.campus_lost_and_found_backend.controller;

import com.example.campus_lost_and_found_backend.model.ChatMessage;
import com.example.campus_lost_and_found_backend.repository.ChatMessageRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class ChatMessageController {

    private final ChatMessageRepository repo;

    public ChatMessageController(ChatMessageRepository repo) {
        this.repo = repo;
    }

    @PostMapping("/send")
    public ChatMessage sendMessage(@RequestBody ChatMessage msg) {
        return repo.save(msg);
    }

    @GetMapping("/history")
    public List<ChatMessage> getHistory(
            @RequestParam String user1,
            @RequestParam String user2
    ) {
        return repo.findBySenderEmailAndReceiverEmailOrReceiverEmailAndSenderEmailOrderBySentAtAsc(
                user1, user2, user2, user1
        );
    }
}