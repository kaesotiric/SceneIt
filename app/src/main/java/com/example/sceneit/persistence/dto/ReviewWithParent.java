package com.example.sceneit.persistence.dto;

/**
 * Information about reviews that could possibly be a comment, which has a parent review
 */
public class ReviewWithParent {

    private final ReviewDetails reviewDetails;
    private final ParentReviewSummary parentReviewSummary;

    public ReviewWithParent(ReviewDetails reviewDetails, ParentReviewSummary parentReviewSummary) {
        this.reviewDetails = reviewDetails;
        this.parentReviewSummary = parentReviewSummary;
    }

    public ReviewDetails getReviewDetails() {
        return reviewDetails;
    }

    public ParentReviewSummary getParentReviewSummary() {
        return parentReviewSummary;
    }
}
