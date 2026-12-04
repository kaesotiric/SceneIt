package com.example.sceneit.business.services.review.dto;

import com.example.sceneit.business.domain.entities.LikeType;

import java.time.Instant;

/**
 * The information of a review that we assume is not a comment under other reviews.<br/>
 * The same with {@link com.example.sceneit.persistence.dto.ReviewDetails} for now,
 *      just to avoid ui depending directly on persistence layer's dto.
 */
public class ReviewInfo {

    private final long id;
    private final long accountId;
    private final String authorNickname;
    private final Long movieId; // null if this is a comment
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Integer rating; // null if this is a comment
    private final String content;
    private final int likes;
    private final int dislikes;
    private final LikeType likeType;
    private final boolean hasComments;

    public ReviewInfo(long id, long accountId, String authorNickname,
                      Long movieId, Instant createdAt, Instant updatedAt, Integer rating, String content,
                      int likes, int dislikes, LikeType likeType,
                      boolean hasComments) {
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
        this.likeType = likeType;
        this.hasComments = hasComments;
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

    public int getLikes() {
        return likes;
    }

    public int getDislikes() {
        return dislikes;
    }

    public LikeType getLikeType() {
        return likeType;
    }

    public boolean hasComments() {
        return hasComments;
    }
}
