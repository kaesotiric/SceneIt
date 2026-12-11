package com.example.sceneit.persistence.dto;

/**
 * Information summary about a review(comment)'s parent review.<br/>
 * Would only contain the parent review's author id, name, and content.<br/>
 * Ratings are not included since the parent review of a comment could also be another comment.
 */
public class ParentReviewSummary {

    private final long reviewId;
    private final long authorId;
    private final String authorNickname;
    private final String content;

    public ParentReviewSummary(long reviewId, long authorId, String authorNickname, String content) {
        this.reviewId = reviewId;
        this.authorId = authorId;
        this.authorNickname = authorNickname;
        this.content = content;
    }

    public long getReviewId() {
        return reviewId;
    }

    public long getAuthorId() {
        return authorId;
    }

    public String getAuthorNickname() {
        return authorNickname;
    }

    public String getContent() {
        return content;
    }
}
