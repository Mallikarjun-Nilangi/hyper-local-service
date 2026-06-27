package com.hyperlocal.bookings.controller;

import com.hyperlocal.bookings.model.ServiceCategory;
import com.hyperlocal.bookings.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings/categories")
public class CategoryController {

    private static final Logger log = LoggerFactory.getLogger(CategoryController.class);

    @Autowired
    private BookingService bookingService;

    @GetMapping
    public ResponseEntity<List<ServiceCategory>> getAllCategories() {
        log.info("GET request for all service categories");
        return ResponseEntity.ok(bookingService.getAllCategories());
    }

    @PostMapping
    public ResponseEntity<?> createCategory(@RequestBody ServiceCategory category) {
        log.info("POST request to create category: {}", category.getName());
        try {
            ServiceCategory saved = bookingService.createCategory(category);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            log.error("Failed to create category: {}: {}", category.getName(), e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
