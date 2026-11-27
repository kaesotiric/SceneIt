package com.example.sceneit.persistence.dto;

import java.time.Instant;

public class ReviewWithAuthor {
    private final long id;
    private final long accountId;
    private final String authorNickname;
    private final long movieId;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final int rating;
    private final String content;
    private final int likes;
    private final int dislikes;

    public ReviewWithAuthor(long id, long accountId, String authorNickname,
                            long movieId, Instant createdAt, Instant updatedAt, int rating, String content, int likes, int dislikes) {
        this.id = id;
        this.accountId = accountId;
        this.authorNickname = authorNickname;
        this.movieId = movieId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.rating = rating;
        this.content = content;
        this.likes = likes;
        this.dislikes = dislikes;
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

    public int getLikes() {
        return likes;
    }

    public int getDislikes() {
        return dislikes;
    }
}
