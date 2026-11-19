package com.example.sceneit.presentation;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import com.example.sceneit.R;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ReviewInfo;

public class ReviewActionHandler implements ReviewAdapter.OnReviewActionListener {

    private final Context context;
    private final ReviewService reviewService;
    private final Runnable onReviewDeletedCallback;
    private final MovieDetailsActivity movieDetailsActivity; //used for loading in messages in delete

    public ReviewActionHandler(Context context, ReviewService reviewService, Runnable onReviewDeletedCallback, MovieDetailsActivity movieDetailsActivity) {
        this.context = context;
        this.reviewService = reviewService;
        this.onReviewDeletedCallback = onReviewDeletedCallback;
        this.movieDetailsActivity = movieDetailsActivity;
    }

    @Override
    public void onEditReview(ReviewInfo review) {
        Intent intent = new Intent(context, CreateReviewActivity.class);
        intent.putExtra(CreateReviewActivity.EXTRA_MOVIE_ID, MovieDetailsActivity.EXTRA_MOVIE_ID);
        intent.putExtra(CreateReviewActivity.EXTRA_REVIEW_ID, review.getId());
        context.startActivity(intent);
    }

    @Override
    public void onDeleteReview(ReviewInfo review) {
        TextView reviewDeleted = movieDetailsActivity.findViewById(R.id.reviewDeleted);
        TextView reviewDeleteError = movieDetailsActivity.findViewById(R.id.reviewDeleteError);
        try {
            reviewService.deleteReview(review.getId());
            onReviewDeletedCallback.run();
            reviewDeleted.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            reviewDeleteError.setVisibility(View.VISIBLE);
        }
    }
}