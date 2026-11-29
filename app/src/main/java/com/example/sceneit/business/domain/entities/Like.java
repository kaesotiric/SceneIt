package com.example.sceneit.business.domain.entities;

public class Like {
    private final long reviewId;
    private final long accountId;
    private final LikeType likeType;

    public Like(long reviewId, long accountId, LikeType likeType) {
        this.reviewId = reviewId;
        this.accountId = accountId;
        this.likeType = likeType;
    }

    public long getReviewId() {
        return reviewId;
    }

    public long getAccountId() {
        return accountId;
    }

    public LikeType getLikeType() {
        return likeType;
    }
}
