package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Review;

import java.util.List;

public interface ReviewPersistence {

    void addReview(Review review);

    List<Review> getReviewsByMovieID(Long movieID);

    void updateReview(Review review);

}
