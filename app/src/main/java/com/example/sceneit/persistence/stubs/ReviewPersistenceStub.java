package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ReviewPersistenceStub implements ReviewPersistence {

    private final List<Review> reviews;

    public ReviewPersistenceStub() {
        reviews = new ArrayList<>();
        reviews.add(new Review(1L, 1, 1, Instant.now(), Instant.now(), 1, "Boy I really hate this movie!!"));
        reviews.add(new Review(2L, 1, 2,Instant.now(), Instant.now(), 5, "Boy this movie was great!"));
        reviews.add(new Review(3L, 2, 1, Instant.now(), Instant.now(), 3, "That movie sure existed!"));
    }

    @Override
    public long addReview(Review review) {
        reviews.add(review);
        return review.getId();
    }

    @Override
    public List<Review> getReviewsByMovieID(Long movieID) {
        List<Review> specificReviews = new ArrayList<>();
        for(Review review: reviews) {
            if(review.getMovieId() == movieID) {
                specificReviews.add(review);
            }
        }
        return specificReviews;
    }

    @Override
    public void updateReview(Review review) {
        for(int i = 0; i < reviews.size(); i++) {
            if(reviews.get(i).getId() == review.getId()) {
                reviews.set(i, review);
            }
        }
    }
}
