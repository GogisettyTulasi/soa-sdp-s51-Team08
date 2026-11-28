package com.klef.sdp.service;

import java.util.List;
import com.klef.sdp.dto.ReviewRequest;
import com.klef.sdp.dto.ReviewResponse;

public interface ReviewService {

    ReviewResponse addReview(ReviewRequest request);

    List<ReviewResponse> getReviewsByEventId(Long eventId);
}