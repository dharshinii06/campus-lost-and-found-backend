package com.example.campus_lost_and_found_backend.controller;

import com.example.campus_lost_and_found_backend.service.NotificationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test")
@CrossOrigin(origins = "*")
public class MailTestController {

    private final NotificationService notifier;

    public MailTestController(NotificationService notifier) {
        this.notifier = notifier;
    }

    // 🚀 Simple GET endpoint to test email sending
    @GetMapping("/email")
    public String testEmail(@RequestParam String to) {
        notifier.sendMatchEmail(to, "Lost Item Demo", "Main Campus, SRM");
        return "✅ Test email sent successfully to " + to;
    }
}