package com.example.sceneit.business.domain.entities;

import java.time.Instant;

public class Review {

    private final Long id;
    private final long accountId;
    private final Long parentReviewId;
    private final Long movieId;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final int rating;
    private final String content;
    private int likes;
    private int dislikes;


    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from database.<br/>
     *
     * @param id        the review's unique id, primary key
     * @param accountId the account's id, who made the review
     * @param parentReviewId another reviews id, that the review is on
     * @param movieId   the movie's id, that the review is on
     * @param createdAt the instant when the review is created
     * @param updatedAt the last instant when the review is updated
     * @param rating    the review's rating
     * @param content   the review's content
     */
    public Review(Long id, long accountId, Long parentReviewId, Long movieId, Instant createdAt, Instant updatedAt,
                  int rating, String content) {
        this.id = id;
        this.accountId = accountId;
        this.parentReviewId = parentReviewId;
        this.movieId = movieId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.rating = rating;
        this.content = content;
        this.likes = 0;
        this.dislikes = 0;
    }

    public long getId() {
        return id;
    }

    public long getAccountId() {
        return accountId;
    }

    public long getParentReviewId() {return parentReviewId;}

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

    public void addLikesAndDislikes(boolean isLike, int numLikes) {
        if(isLike) {
            likes += numLikes;
        }
        else {
            dislikes += numLikes;
        }
    }
}
