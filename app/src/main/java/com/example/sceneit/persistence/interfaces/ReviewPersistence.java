package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.dto.ReviewDetails;
import com.example.sceneit.persistence.dto.ReviewLike;

import java.util.List;

public interface ReviewPersistence {

    long addReview(Review review);

    List<ReviewDetails> getReviewsByMovieID(Long movieID, Long accountID);

    List<ReviewDetails> getCommentsByReviewID(Long reviewID, Long accountID);

    void updateReview(Review review);

    void deleteReview(long reviewId);

    Long getAuthorIdByReviewId(long reviewId);

    ReviewLike getLikesByReviewID(Long reviewID, Long accountID);

    List<ReviewDetails> getReviewsByAccountID(Long accountID);

    ReviewDetails getReviewByID(Long reviewID, Long accountID);
}
