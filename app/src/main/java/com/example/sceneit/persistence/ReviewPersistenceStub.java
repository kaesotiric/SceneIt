package com.example.sceneit.persistence;

import com.example.sceneit.domain.entities.Review;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ReviewPersistenceStub implements ReviewPersistence {

    private final List<Review> reviews;

    public ReviewPersistenceStub() {
        reviews = new ArrayList<>();
        reviews.add(new Review(1, 1, 1, Instant.now(), Instant.now(), 1, "Boy I really hate this movie!!", "Bad Movie!!!"));
        reviews.add(new Review(2, 1, 2,Instant.now(), Instant.now(), 5, "Boy this movie was great!", "Great Movie!!!"));
        reviews.add(new Review(3, 2, 1, Instant.now(), Instant.now(), 3, "That movie sure existed!", "Decent Movie!!!"));
    }

    @Override
    public void addReview(Review review) {
        reviews.add(review);
    }

    @Override
    public List<Review> getReviewsByMovieID(int movieID) {
        List<Review> specificReviews = new ArrayList<>();
        for(Review review: reviews) {
            if(review.getMovieId() == movieID) {
                specificReviews.add(review);
            }
        }
        return specificReviews;
    }
}
