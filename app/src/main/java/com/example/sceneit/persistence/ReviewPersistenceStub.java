package com.example.sceneit.persistence;

import com.example.sceneit.domain.Review;

import java.time.Instant;
import java.util.ArrayList;

public class ReviewPersistenceStub implements ReviewPersistence{

    public ArrayList<Review> reviews;

    public ReviewPersistenceStub() {
        reviews = new ArrayList<>();
        reviews.add(new Review(1, 1, 1, Instant.now(), Instant.now(), 1, "Boy I really hate this movie!!"));
        reviews.add(new Review(2, 1, 2,Instant.now(), Instant.now(), 5, "Boy this movie was great!"));
        reviews.add(new Review(3, 2, 1, Instant.now(), Instant.now(), 3, "That movie sure existed!"));
    }

    @Override
    public void addReview(Review review) {
        reviews.add(review);
    }

    @Override
    public ArrayList<Review> getReviewsByMovieID(int movieID) {
        ArrayList<Review> specificReviews = new ArrayList<>();
        for(Review review: reviews) {
            if(review.getMovieId() == movieID) {
                specificReviews.add(review);
            }
        }
        return specificReviews;
    }
}
