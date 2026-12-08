package com.example.sceneit.presentation;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sceneit.R;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ReviewInfo;

public class ReviewActionHandler implements ReviewAdapter.OnReviewActionListener {

    private final Context context;
    private final long movieId;
    private final ReviewService reviewService;
    private final Runnable onReviewDeletedCallback;

    public ReviewActionHandler(Context context, long movieId, ReviewService reviewService, Runnable onReviewDeletedCallback) {
        this.context = context;
        this.movieId = movieId;
        this.reviewService = reviewService;
        this.onReviewDeletedCallback = onReviewDeletedCallback;
    }

    @Override
    public void onEditReview(ReviewInfo review) {
        Intent intent = new Intent(context, CreateReviewActivity.class);
        intent.putExtra(CreateReviewActivity.EXTRA_MOVIE_ID, movieId);
        intent.putExtra(CreateReviewActivity.EXTRA_REVIEW_ID, review.getId());
        context.startActivity(intent);
    }

    @Override
    public void onDeleteReview(ReviewInfo review) {
        try {
            reviewService.deleteReview(review.getId());
            onReviewDeletedCallback.run();
            Toast.makeText(this.context, R.string.review_deleted, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this.context, R.string.review_delete_error, Toast.LENGTH_LONG).show();
        }
    }
}