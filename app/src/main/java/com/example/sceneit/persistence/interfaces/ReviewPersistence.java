package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.dto.ReviewWithAuthor;

import java.util.List;

public interface ReviewPersistence {

    long addReview(Review review);

    List<ReviewWithAuthor> getReviewsByMovieID(Long movieID);

    void updateReview(Review review);

    void deleteReview(long reviewId);

    Long getAuthorIdByReviewId(long reviewId);

    void addLikeOrDislike(boolean isLike, long reviewId);

    void subtractLikeOrDislike(boolean isLike, long reviewId);
}
