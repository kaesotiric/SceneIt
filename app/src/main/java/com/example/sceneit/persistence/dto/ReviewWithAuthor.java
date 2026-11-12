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


    public ReviewWithAuthor(long id, long accountId, String authorNickname,
                            long movieId, Instant createdAt, Instant updatedAt, int rating, String content) {
        this.id = id;
        this.accountId = accountId;
        this.authorNickname = authorNickname;
        this.movieId = movieId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.rating = rating;
    }

}
