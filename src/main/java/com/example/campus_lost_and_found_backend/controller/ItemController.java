package com.example.campus_lost_and_found_backend.controller;

import com.example.campus_lost_and_found_backend.model.Item;
import com.example.campus_lost_and_found_backend.model.User;
import com.example.campus_lost_and_found_backend.repository.ItemRepository;
import com.example.campus_lost_and_found_backend.repository.UserRepository;
import com.example.campus_lost_and_found_backend.service.NotificationService;
import com.example.campus_lost_and_found_backend.util.MatchUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/items")
@CrossOrigin(origins = "*")
public class ItemController {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final NotificationService notifier;

    // 🛎️ In-memory notifications list (for frontend live fetching)
    private final List<Map<String, String>> notifications = new CopyOnWriteArrayList<>();

    public ItemController(ItemRepository itemRepository, UserRepository userRepository, NotificationService notifier) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.notifier = notifier;
    }

    // 🟢 Create new item with auto-match + user linking
    @PostMapping
    public Item createItem(@RequestBody Item newItem) {
        // 🧠 Link item to logged-in user using email (sent from frontend)
        if (newItem.getUser() != null && newItem.getUser().getEmail() != null) {
            String jwtUserEmail = newItem.getUser().getEmail();
            User loggedInUser = userRepository.findByEmail(jwtUserEmail)
                    .orElseThrow(() -> new RuntimeException("User not found for email: " + jwtUserEmail));
            newItem.setUser(loggedInUser);
        } else {
            throw new RuntimeException("Missing user info in request");
        }

        // 💾 Save the item
        Item saved = itemRepository.save(newItem);

        // 🧠 Auto-match logic (find opposite type items)
        List<Item> oppositeItems = itemRepository.findAll().stream()
                .filter(i -> !i.getId().equals(saved.getId()))
                .filter(i -> !i.getStatus().equals(saved.getStatus())) // e.g. LOST vs FOUND
                .filter(i -> i.getCategory().equals(saved.getCategory()))
                .toList();

        for (Item other : oppositeItems) {
            double titleScore = MatchUtil.similarity(saved.getTitle(), other.getTitle());
            double descScore = MatchUtil.similarity(saved.getDescription(), other.getDescription());
            double totalScore = (titleScore * 0.6) + (descScore * 0.4); // weighted scoring

            if (totalScore >= 0.45) { // ✅ threshold for possible match
                System.out.println("💡 Auto-match found between: " + saved.getTitle() + " and " + other.getTitle());

                try {
                    // ✉️ Send real email to both matched users
                    if (saved.getUser() != null && saved.getUser().getEmail() != null) {
                        notifier.sendMatchEmail(
                                saved.getUser().getEmail(),
                                saved.getTitle(),
                                saved.getLocation()
                        );
                    }

                    if (other.getUser() != null && other.getUser().getEmail() != null) {
                        notifier.sendMatchEmail(
                                other.getUser().getEmail(),
                                other.getTitle(),
                                other.getLocation()
                        );
                    }

                    // 🛎️ Add live notification for frontend
                    notifications.add(Map.of(
                            "message", "📢 SRMIST Notification: A match found between \"" + saved.getTitle() +
                                    "\" and \"" + other.getTitle() + "\" near " + saved.getLocation() + ".",
                            "time", LocalDateTime.now().toString()
                    ));

                } catch (Exception e) {
                    System.err.println("⚠️ Failed to send notification: " + e.getMessage());
                }
            }
        }

        return saved;
    }

    // 🔵 Get all items
    @GetMapping
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    // 🟣 Get single item by ID
    @GetMapping("/{id}")
    public Item getItem(@PathVariable Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));
    }

    // 🟠 Update existing item
    @PutMapping("/{id}")
    public Item updateItem(@PathVariable Long id, @RequestBody Item newItem) {
        return itemRepository.findById(id)
                .map(item -> {
                    item.setTitle(newItem.getTitle());
                    item.setDescription(newItem.getDescription());
                    item.setCategory(newItem.getCategory());
                    item.setStatus(newItem.getStatus());
                    item.setLocation(newItem.getLocation());
                    item.setImageUrl(newItem.getImageUrl());
                    return itemRepository.save(item);
                })
                .orElseThrow(() -> new RuntimeException("Item not found"));
    }

    // 🔴 Delete item (with image cleanup)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Long id) {
        return itemRepository.findById(id).map(item -> {
            // 🗑️ Delete image file if present
            if (item.getImageUrl() != null && item.getImageUrl().contains("/uploads/")) {
                try {
                    String fileName = item.getImageUrl().substring(item.getImageUrl().lastIndexOf("/") + 1);
                    File file = new File(System.getProperty("user.dir") + "/uploads/" + fileName);
                    if (file.exists()) file.delete();
                } catch (Exception e) {
                    System.err.println("⚠️ Failed to delete image file: " + e.getMessage());
                }
            }

            itemRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Item deleted successfully"));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // 🛎️ Notification endpoint (for frontend polling)
    @GetMapping("/notifications")
    public List<Map<String, String>> getNotifications() {
        return notifications;
    }
}