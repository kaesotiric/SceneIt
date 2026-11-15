package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.dto.ReviewWithAuthor;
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
    public List<ReviewWithAuthor> getReviewsByMovieID(Long movieID) {
        List<ReviewWithAuthor> specificReviews = new ArrayList<>();
        for(Review review: reviews) {
            if(review.getMovieId() == movieID) {
                ReviewWithAuthor reviewWithAuthor = new ReviewWithAuthor(review.getId(), review.getAccountId(), "Jimmy", review.getMovieId(), review.getCreatedAt(), review.getUpdatedAt(), review.getRating(), review.getContent());
                specificReviews.add(reviewWithAuthor);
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

    @Override
    public void deleteReview(long reviewId){
        boolean deleted = false;
        for (int i = 0; i < reviews.size() && !deleted; i++) {
            if(reviews.get(i).getId() == reviewId){
                reviews.remove(i);
            }
        }
    }

    @Override
    public Long getAuthorIdByReviewId(long reviewId){
        for (Review review : reviews) {
            if(review.getId() == reviewId)
                return review.getAccountId();
        }
        return null;
    }

}
