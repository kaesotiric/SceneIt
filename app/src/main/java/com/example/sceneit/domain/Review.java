package com.example.sceneit.domain;

import java.time.Instant;

public class Review {

    private final long id;
    private final long accountId;
    private final long movieId;
    private final Instant createdAt;
    private Instant updatedAt;
    private int rating;
    private String content;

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
        this.validateInvariants();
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

    private void validateInvariants(){
        if (id < 1)
            throw new IllegalArgumentException("Review's id must >= 1, but is " + id);
        if (accountId < 1)
            throw new IllegalArgumentException("Review's reviewer's account id must >= 1, but is " + accountId);
        if (movieId < 1)
            throw new IllegalArgumentException("Review's movie's id must >= 1, but is " + movieId);
        if(createdAt == null)
            throw new IllegalArgumentException("Review's creation time must not be null");
        if(updatedAt == null)
            throw new IllegalArgumentException("Review's update time must not be null");
        if(updatedAt.isBefore(createdAt))
            throw new IllegalArgumentException("Review's update time must not be before the creation time");
        if (rating < RATING_MIN || rating > RATING_MAX)
            throw new IllegalArgumentException("Review's rating must be between 1 - 5, but is " + rating);
        if(content == null || content.isEmpty())
            throw new IllegalArgumentException("Review's content must not be empty, but is empty");
    }

}
