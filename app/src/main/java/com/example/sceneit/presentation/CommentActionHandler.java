package com.example.sceneit.presentation;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import com.example.sceneit.R;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ReviewInfo;

public class CommentActionHandler implements ReviewAdapter.OnReviewActionListener {

    private final Context context;
    private final long parentId;
    private final ReviewService reviewService;
    private final Runnable onCommentDeletedCallback;
    private final MovieDetailsActivity movieDetailsActivity; //used for loading in messages in delete

    public CommentActionHandler(Context context, long parentId, ReviewService reviewService, Runnable onCommentDeletedCallback, MovieDetailsActivity movieDetailsActivity) {
        this.context = context;
        this.parentId = parentId;
        this.reviewService = reviewService;
        this.onCommentDeletedCallback = onCommentDeletedCallback;
        this.movieDetailsActivity = movieDetailsActivity;
    }

    @Override
    public void onEditReview(ReviewInfo review) {
        Intent intent = new Intent(context, CreateCommentActivity.class);
        intent.putExtra(CreateCommentActivity.EXTRA_PARENT_ID, parentId);
        intent.putExtra(CreateCommentActivity.EXTRA_REVIEW_ID, review.getId());
        context.startActivity(intent);
    }

    @Override
    public void onDeleteReview(ReviewInfo review) {
        TextView commentDeleted = movieDetailsActivity.findViewById(R.id.commentDeleted);
        TextView commentDeletedError = movieDetailsActivity.findViewById(R.id.commentDeleteError);
        try {
            reviewService.deleteReview(review.getId());
            onCommentDeletedCallback.run();
            commentDeleted.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            commentDeletedError.setVisibility(View.VISIBLE);
        }
    }
}