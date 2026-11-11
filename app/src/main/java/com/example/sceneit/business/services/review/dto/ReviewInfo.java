package com.example.sceneit.business.services.review.dto;

import java.time.Instant;

/**
 * Holds display information of a review.
 */
public class ReviewInfo {

    private final long id;
    private final long accountId;
    private final String authorUsername;
    private final String authorNickname;
    private final long movieId;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final int rating;
    private final String content;


    public ReviewInfo(long id, long accountId, String authorUsername, String authorNickname,
                      long movieId, Instant createdAt, Instant updatedAt, int rating, String content) {
        this.id = id;
        this.accountId = accountId;
        this.authorUsername = authorUsername;
        this.authorNickname = authorNickname;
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

    public String getAuthorUsername() {
        return authorUsername;
    }

    public String getAuthorNickname() {
        return authorNickname;
    }

    public long getMovieId() {
        return movieId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public int getRating() {
        return rating;
    }

    public String getContent() {
        return content;
    }
}
