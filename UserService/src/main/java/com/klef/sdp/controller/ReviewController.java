package com.klef.sdp.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;

import com.klef.sdp.dto.ReviewRequest;
import com.klef.sdp.dto.ReviewResponse;
import com.klef.sdp.service.ReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/user/review")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ReviewController {

    private final ReviewService service;

    @PostMapping("/add")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ReviewResponse> addReview(
            @RequestBody ReviewRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addReview(request));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<ReviewResponse>> getReviewsByEventId(
            @PathVariable Long eventId) {

        return ResponseEntity.ok(service.getReviewsByEventId(eventId));
    }
}