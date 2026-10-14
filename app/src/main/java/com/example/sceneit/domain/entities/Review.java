package com.example.sceneit.domain.entities;

import java.time.Instant;

public class Review {

    private final long id;
    private final long accountId;
    private final long movieId;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final int rating;
    private final String content;

    public static final int RATING_MIN = 1;
    public static final int RATING_MAX = 5;

    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from database.<br/>
     *
     * @param id        the review's unique id, primary key
     * @param accountId the account's id, who made the review
     * @param movieId   the movie's id, that the review is on
     * @param createdAt the instant when the review is created
     * @param updatedAt the last instant when the review is updated
     * @param rating    the review's rating, ranged from {@value RATING_MIN} to {@value RATING_MAX}
     * @param content   the review's content
     */
    public Review(long id, long accountId, long movieId, Instant createdAt, Instant updatedAt,
                  int rating, String content) {
        this.id = id;
        this.accountId = accountId;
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
