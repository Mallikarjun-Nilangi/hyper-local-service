package com.hyperlocal.users.controller;

import com.hyperlocal.users.model.User;
import com.hyperlocal.users.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/profile")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<?> getProfile(@PathVariable Long id) {
        log.info("Received GET profile request for user ID: {}", id);
        try {
            User user = userService.getProfile(id);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            log.error("Failed to retrieve profile for user ID: {}: {}", id, e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfile(@PathVariable Long id, @RequestBody User profileUpdate) {
        log.info("Received PUT profile update request for user ID: {}", id);
        try {
            User updated = userService.updateProfile(id, profileUpdate);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            log.error("Failed to update profile for user ID: {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
