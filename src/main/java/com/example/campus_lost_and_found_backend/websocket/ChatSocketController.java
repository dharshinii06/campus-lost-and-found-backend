package com.example.campus_lost_and_found_backend.websocket;

import com.example.campus_lost_and_found_backend.model.ChatMessage;
import com.example.campus_lost_and_found_backend.repository.ChatMessageRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class ChatSocketController {

    private final ChatMessageRepository repo;

    public ChatSocketController(ChatMessageRepository repo) {
        this.repo = repo;
    }

    @MessageMapping("/sendMessage")  // frontend sends to /app/sendMessage
    @SendTo("/topic/messages")       // all subscribed users receive from /topic/messages
    public ChatMessage sendMessage(ChatMessage message) {
        repo.save(message);
        return message; // this is what gets broadcast
    }
}