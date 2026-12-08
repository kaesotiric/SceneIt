package com.example.sceneit.business.services.review.dto;

/**
 * Holds data required to update a review
 */
public class UpdateRequest {

    private final long reviewId;
    private final int rating;
    private final String content;

    public UpdateRequest(long reviewId, int rating, String content) {
        this.reviewId = reviewId;
        this.rating = rating;
        this.content = content;
    }

    public long getReviewId() {
        return reviewId;
    }

    public int getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }

}
