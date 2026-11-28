package com.klef.sdp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.klef.sdp.dto.ReviewRequest;
import com.klef.sdp.dto.ReviewResponse;
import com.klef.sdp.entity.Review;
import com.klef.sdp.repository.ReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository repository;

    @Override
    public ReviewResponse addReview(ReviewRequest request) {

        Review review = new Review();

        review.setUserId(request.getUserId());
        review.setEventId(request.getEventId());
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCreatedAt(LocalDateTime.now());

        return mapToResponse(repository.save(review));
    }

    @Override
    public List<ReviewResponse> getReviewsByEventId(Long eventId) {

        return repository.findByEventId(eventId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private ReviewResponse mapToResponse(Review review) {

        ReviewResponse response = new ReviewResponse();

        response.setReviewId(review.getReviewId());
        response.setUserId(review.getUserId());
        response.setEventId(review.getEventId());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt());

        return response;
    }
} 