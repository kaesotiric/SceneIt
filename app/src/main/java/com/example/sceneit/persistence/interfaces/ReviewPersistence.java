package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.dto.ReviewDetails;
import com.example.sceneit.persistence.dto.ReviewLike;
import com.example.sceneit.persistence.dto.ReviewWithParent;

import java.util.List;

public interface ReviewPersistence {

    long addReview(Review review);

    List<ReviewDetails> getReviewsByMovieID(Long movieID, Long accountID);

    List<ReviewDetails> getCommentsByReviewID(Long reviewID, Long accountID);

    void updateReview(Review review);

    void deleteReview(long reviewId);

    Long getAuthorIdByReviewId(long reviewId);

    ReviewLike getLikesByReviewID(Long reviewID, Long accountID);

    List<ReviewWithParent> getReviewsByAccountID(Long accountID);

    ReviewDetails getReviewByID(Long reviewID, Long accountID);
}
