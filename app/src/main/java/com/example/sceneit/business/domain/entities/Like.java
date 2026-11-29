package com.example.sceneit.business.domain.entities;

public class Like {
    private final long reviewId;
    private final long movieId;
    private final LikeType likeType;

    public Like(long reviewId, long movieId, LikeType likeType) {
        this.reviewId = reviewId;
        this.movieId = movieId;
        this.likeType = likeType;
    }

    public long getReviewId() {
        return reviewId;
    }

    public long getMovieId() {
        return movieId;
    }

    public LikeType getLikeType() {
        return likeType;
    }
}
