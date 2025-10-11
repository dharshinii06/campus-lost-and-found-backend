package com.example.campus_lost_and_found_backend.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendMatchEmail(String to, String itemTitle, String location) {
        try {
            System.out.println("📧 Sending real email to: " + to);

            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject("🎒 Campus Lost & Found – Match Found!");
            msg.setText(
                "Hello!\n\n" +
                "We found a possible match for your lost item \"" + itemTitle + "\" near:\n" +
                location + "\n\n" +
                "Visit the portal to verify and claim it.\n\n" +
                "Best,\nCampus Lost & Found Team"
            );

            mailSender.send(msg);
            System.out.println("✅ Email successfully sent to: " + to);

        } catch (Exception e) {
            System.err.println("❌ Failed to send email: " + e.getMessage());
        }
    }
}