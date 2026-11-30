package com.example.sceneit.persistence.dto;

import com.example.sceneit.business.domain.entities.LikeType;

import java.time.Instant;

public class ReviewDetails {
    private final long id;
    private final long accountId;
    private final String authorNickname;
    private final Long movieId;
    private final Long parentReviewId;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final int rating;
    private final String content;
    private final int likes;
    private final int dislikes;
    private final LikeType likeType; // whether the current logged in user liked/disliked this review, null if the user never liked/disliked.

    public ReviewDetails(long id, long accountId, String authorNickname,
                         Long movieId, Long parentReviewId, Instant createdAt, Instant updatedAt, int rating, String content, int likes, int dislikes, LikeType likeType) {
        this.id = id;
        this.accountId = accountId;
        this.authorNickname = authorNickname;
        this.movieId = movieId;
        this.parentReviewId = parentReviewId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.rating = rating;
        this.content = content;
        this.likes = likes;
        this.dislikes = dislikes;
        this.likeType = likeType;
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

    public int getLikes() {
        return likes;
    }

    public int getDislikes() {
        return dislikes;
    }

    public LikeType getLikeType() {
        return likeType;
    }
}
