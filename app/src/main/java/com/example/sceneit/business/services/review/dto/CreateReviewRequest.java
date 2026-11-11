package com.example.sceneit.business.services.review.dto;

/**
 * Holds data required to create a review.
 */
public class CreateReviewRequest {

    private final long movieId;
    private final int rating;
    private final String content;

    public CreateReviewRequest(long movieId, int rating, String content) {
        this.movieId = movieId;
        this.rating = rating;
        this.content = content;
    }

    public long getMovieId() {
        return movieId;
    }

    public int getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }
}
