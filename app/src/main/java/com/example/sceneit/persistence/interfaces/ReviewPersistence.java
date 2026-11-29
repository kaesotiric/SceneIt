package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.dto.ReviewInfo;

import java.util.List;

public interface ReviewPersistence {

    long addReview(Review review);

    List<ReviewInfo> getReviewsByMovieID(Long movieID, Long accountID);

    List<ReviewInfo> getCommentsByReviewID(Long reviewID, Long accountID);

    void updateReview(Review review);

    void deleteReview(long reviewId);

    Long getAuthorIdByReviewId(long reviewId);
}
