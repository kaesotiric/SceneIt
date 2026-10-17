package com.example.sceneit.persistence;

import com.example.sceneit.domain.entities.Review;

import java.util.List;

public interface ReviewPersistence {

    void addReview(Review review);

    List<Review> getReviewsByMovieID(int movieID);

}
