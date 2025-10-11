package com.example.campus_lost_and_found_backend.controller;

import com.example.campus_lost_and_found_backend.model.Item;
import com.example.campus_lost_and_found_backend.model.User;
import com.example.campus_lost_and_found_backend.repository.ItemRepository;
import com.example.campus_lost_and_found_backend.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    public AdminController(ItemRepository itemRepository, UserRepository userRepository) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    // ✅ Get all users
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ✅ Get all items
    @GetMapping("/items")
    public List<Item> getAllItems() {
        return itemRepository.findAll();
    }

    // ✅ Delete item
    @DeleteMapping("/items/{id}")
    public Map<String, String> deleteItem(@PathVariable Long id) {
        itemRepository.deleteById(id);
        return Map.of("message", "Item deleted successfully");
    }

    // ✅ (Optional) Approve item
    @PutMapping("/items/{id}/approve")
    public Map<String, String> approveItem(@PathVariable Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        item.setStatus(com.example.campus_lost_and_found_backend.model.ItemStatus.FOUND);
        itemRepository.save(item);
        return Map.of("message", "Item approved successfully");
    }
}