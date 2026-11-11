package com.example.sceneit.business.services.review.dto;

import java.time.Instant;

/**
 * Holds data required to update a review
 */
public class UpdateReviewRequest {

    private final long reviewId;
    private final long movieId;
    private final long authorAccountId;
    private final Instant createdAt;
    private final int rating;
    private final String content;

    public UpdateReviewRequest(long reviewId, long movieId, long authorAccountId,
                               Instant createdAt, int rating, String content) {
        this.reviewId = reviewId;
        this.movieId = movieId;
        this.authorAccountId = authorAccountId;
        this.createdAt = createdAt;
        this.rating = rating;
        this.content = content;
    }

    public long getReviewId() {
        return reviewId;
    }

    public long getMovieId() {
        return movieId;
    }

    public long getAuthorAccountId() {
        return authorAccountId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public int getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }

}
