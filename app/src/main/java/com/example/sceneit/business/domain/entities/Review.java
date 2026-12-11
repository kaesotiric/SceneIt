package com.example.sceneit.business.domain.entities;

import java.time.Instant;

public class Review {

    private final Long id;
    private final long accountId;
    /// can only be null if the review is a movie review
    private final Long parentReviewId;
    /// can only be null if the review is a comment under a movie review
    private final Long movieId;
    private final Instant createdAt;
    private final Instant updatedAt;
    /// can only be null if the review is a comment under a movie review
    private final Integer rating;
    private final String content;


    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from database.<br/>
     *
     * @param id        the review's unique id, primary key
     * @param accountId the account's id, who made the review
     * @param parentReviewId the id of the review that the current review is under, null if the current review is under a movie instead of another review
     * @param movieId   the movie's id, that the review is on, null if the review is under another review
     * @param createdAt the instant when the review is created
     * @param updatedAt the last instant when the review is updated
     * @param rating    the review's rating, null if the review is under other reviews
     * @param content   the review's content
     */
    public Review(Long id, long accountId, Long parentReviewId, Long movieId, Instant createdAt, Instant updatedAt,
                  Integer rating, String content) {
        this.id = id;
        this.accountId = accountId;
        this.parentReviewId = parentReviewId;
        this.movieId = movieId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.rating = rating;
        this.content = content;
    }

    public long getId() {
        return id;
    }

    public long getAccountId() {
        return accountId;
    }

    public Long getParentReviewId() {
        return parentReviewId;
    }

    public Long getMovieId() {
        return movieId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Integer getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }

}
