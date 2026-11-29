package com.example.sceneit.persistence.dto;

import java.time.Instant;

public class ReviewWithAuthor {
    private final long id;
    private final long accountId;
    private final String authorNickname;
    private final Long movieId;
    private final Long parentReviewId;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final int rating;
    private final String content;

    public ReviewWithAuthor(long id, long accountId, String authorNickname,
                            Long movieId, Long parentReviewId, Instant createdAt, Instant updatedAt, int rating, String content) {
        this.id = id;
        this.accountId = accountId;
        this.authorNickname = authorNickname;
        this.movieId = movieId;
        this.parentReviewId = parentReviewId;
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

    public String getAuthorNickname() {
        return authorNickname;
    }

    public long getMovieId() {
        return movieId;
    }

    public long getParentReviewId() {
        return parentReviewId;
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
