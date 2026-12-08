package com.example.sceneit.business.services.review.dto;

/**
 * Holds data required to create a comment.
 */
public class CreateCommentRequest {

    private final long reviewId;
    private final String content;

    public CreateCommentRequest(long reviewId, String content) {
        this.reviewId = reviewId;
        this.content = content;
    }

    public long getReviewId() {
        return reviewId;
    }

    public String getContent() {
        return content;
    }
}

