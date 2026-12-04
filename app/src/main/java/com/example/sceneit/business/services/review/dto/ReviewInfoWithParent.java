package com.example.sceneit.business.services.review.dto;

/**
 * The information of a review that could possibly contain a parent review
 *      if this review is a comment under other reviews.<br/>
 * The same with {@link com.example.sceneit.persistence.dto.ReviewWithParent} for now,
 *      just to avoid ui depending directly on persistence layer's dto.
 */
public class ReviewInfoWithParent {

    private final ReviewInfo reviewInfo;
    private final ParentReviewInfo parentReviewInfo;

    public ReviewInfoWithParent(ReviewInfo reviewInfo, ParentReviewInfo parentReviewInfo) {
        this.reviewInfo = reviewInfo;
        this.parentReviewInfo = parentReviewInfo;
    }

    public ReviewInfo getReviewInfo() {
        return reviewInfo;
    }

    public ParentReviewInfo getParentReviewInfo() {
        return parentReviewInfo;
    }
}
