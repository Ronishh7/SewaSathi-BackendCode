package com.sewasathi.project.controller;

import com.sewasathi.project.dto.ReviewRequest;
import com.sewasathi.project.model.Review;
import com.sewasathi.project.service.ReviewService;
import com.sewasathi.project.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;

    // Add review
    @PostMapping
    public ResponseEntity<ApiResponse> addReview(@RequestBody ReviewRequest request,
                                                 Authentication authentication) {

        String username = authentication.getName();
        ApiResponse response = reviewService.addReview(request, username);
        return ResponseEntity.ok(response);
    }

    // Get reviews by service
    @GetMapping("/service/{serviceId}")
    public ResponseEntity<List<Review>> getByService(@PathVariable Long serviceId) {
        return ResponseEntity.ok(
                reviewService.getReviewsByService(serviceId)
        );
    }

    // Get reviews by user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(
                reviewService.getReviewsByUser(userId)
        );
    }
}