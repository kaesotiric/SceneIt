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
    private final String title;


    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from database.<br/>
     *
     * @param id        the review's unique id, primary key
     * @param accountId the account's id, who made the review
     * @param movieId   the movie's id, that the review is on
     * @param createdAt the instant when the review is created
     * @param updatedAt the last instant when the review is updated
     * @param rating    the review's rating
     * @param content   the review's content
     * @param title the review's title
     */
    public Review(long id, long accountId, long movieId, Instant createdAt, Instant updatedAt,
                  int rating, String content, String title) {
        this.id = id;
        this.accountId = accountId;
        this.movieId = movieId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.rating = rating;
        this.content = content;
        this.title = title;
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

    public String getTitle() {return title; }

}
