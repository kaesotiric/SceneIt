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
    private final MovieDetailsActivity movieDetailsActivity; //used for loading in messages in delete

    public ReviewActionHandler(Context context, long movieId, ReviewService reviewService, Runnable onReviewDeletedCallback, MovieDetailsActivity movieDetailsActivity) {
        this.context = context;
        this.movieId = movieId;
        this.reviewService = reviewService;
        this.onReviewDeletedCallback = onReviewDeletedCallback;
        this.movieDetailsActivity = movieDetailsActivity;
    }

    @Override
    public void onEditReview(ReviewInfo review) {
        Intent intent = new Intent(context, CreateReviewActivity.class);
        intent.putExtra(MovieDetailsActivity.EXTRA_MOVIE_ID, movieId);
        intent.putExtra("reviewId", review.getId());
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
            reviewDeleteError.setText(e.getMessage());
            reviewDeleteError.setVisibility(View.VISIBLE);
        }
    }
}