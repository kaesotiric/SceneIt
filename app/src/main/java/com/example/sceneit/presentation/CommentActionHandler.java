package com.example.sceneit.presentation;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sceneit.R;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ReviewInfo;

public class CommentActionHandler implements ReviewAdapter.OnReviewActionListener {

    private final Context context;
    private final long parentId;
    private final ReviewService reviewService;
    private final Runnable onCommentDeletedCallback;

    public CommentActionHandler(Context context, long parentId, ReviewService reviewService, Runnable onCommentDeletedCallback) {
        this.context = context;
        this.parentId = parentId;
        this.reviewService = reviewService;
        this.onCommentDeletedCallback = onCommentDeletedCallback;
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
        try {
            reviewService.deleteReview(review.getId());
            onCommentDeletedCallback.run();
            Toast.makeText(this.context, R.string.comment_deleted, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this.context, R.string.comment_delete_error, Toast.LENGTH_LONG).show();
        }
    }
}