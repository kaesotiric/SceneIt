package com.example.sceneit.presentation;

import android.content.Intent;
import android.view.View;
import android.widget.Button;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ReviewInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MovieDetailsReviews {
    private final MovieDetailsActivity activity;
    private final long movieId;
    private final ReviewService reviewService;
    private final ExpandableGridView reviewGrid;
    private final Button reviewButton;

    public MovieDetailsReviews(MovieDetailsActivity activity, long movieId) {
        this.activity = activity;
        this.movieId = movieId;
        this.reviewService = Services.getReviewService(activity);
        this.reviewGrid = activity.findViewById(R.id.reviewGrid);
        this.reviewButton = activity.findViewById(R.id.createReview);
    }

    public void loadReviews() {
        AccountInfo currentAccount = Services.getSessionManager().getCurrentAccount();
        List<ReviewInfo> reviews = new ArrayList<>(reviewService.getAllReviewsByMovieId(movieId));

        boolean hasUserReviewed = false;

        if (currentAccount != null) {
            // Find the current user's review and move it to the top
            for (int i = 0; i < reviews.size(); i++) {
                ReviewInfo review = reviews.get(i);
                if (Objects.equals(review.getAccountId(), currentAccount.getId())) {
                    hasUserReviewed = true;
                    reviews.remove(i);
                    reviews.add(0, review);
                    break;
                }
            }
        }

        // Handle button visibility and click behavior
        if (currentAccount == null) {
            reviewButton.setVisibility(View.VISIBLE);
            reviewButton.setText(R.string.review_sign_in);
            reviewButton.setOnClickListener(v ->
                    activity.startActivity(new Intent(activity, SignInActivity.class)));
        } else if (hasUserReviewed) {
            // Hide the button since they already wrote a review
            reviewButton.setVisibility(View.GONE);
        } else {
            reviewButton.setVisibility(View.VISIBLE);
            reviewButton.setText(R.string.review_button);
            reviewButton.setOnClickListener(v -> {
                Intent intent = new Intent(activity, CreateReviewActivity.class);
                intent.putExtra(CreateReviewActivity.EXTRA_MOVIE_ID, CreateReviewActivity.EXTRA_REVIEW_ID);
                activity.startActivity(intent);
            });
        }

        ReviewAdapter.OnReviewActionListener listener = new ReviewActionHandler(
                activity, reviewService, this::loadReviews, activity
        );
        ReviewAdapter adapter = new ReviewAdapter(activity, reviews, currentAccount, listener);

        reviewGrid.setAdapter(adapter);
    }
}
