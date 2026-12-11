package com.example.sceneit.business.services.review.dto;

/**
 * The information of a review that is known to be the parent of a comment.<br/>
 * The same with {@link com.example.sceneit.persistence.dto.ParentReviewSummary} for now,
 *      just to avoid ui depending directly on persistence layer's dto.
 */
public class ParentReviewInfo {

    private final long reviewId;
    private final long authorId;
    private final String authorName;
    private final String content;

    public ParentReviewInfo(long reviewId, long authorId, String authorName, String content) {
        this.reviewId = reviewId;
        this.authorId = authorId;
        this.authorName = authorName;
        this.content = content;
    }

    public long getReviewId() {
        return reviewId;
    }

    public long getAuthorId() {
        return authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getContent() {
        return content;
    }

}
