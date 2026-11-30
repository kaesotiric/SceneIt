package com.example.sceneit.presentation;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sceneit.R;
import com.example.sceneit.application.Services;
import com.example.sceneit.business.domain.ReviewValidationException;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.exceptions.AuthorizationException;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.CreateReviewRequest;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.services.review.dto.UpdateReviewRequest;

import java.time.Instant;
import java.util.List;

public class CreateReviewActivity extends AppCompatActivity {
    public static final String EXTRA_MOVIE_ID = "movieId";
    public static final String EXTRA_ACCOUNT_ID = "accountId";
    public static final String EXTRA_REVIEW_ID = "reviewId";

    private long movieId;
    private long accountId;
    private long reviewId;
    private Instant originalCreatedAt;
    private ReviewService reviewService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_review);

        movieId = getIntent().getLongExtra(EXTRA_MOVIE_ID, -1);
        accountId = getIntent().getLongExtra(EXTRA_ACCOUNT_ID, -1);
        reviewId = getIntent().getLongExtra(EXTRA_REVIEW_ID, -1);

        if (movieId == -1) {
            finish();
            return;
        }

        reviewService = Services.getReviewService(this);

        // Bind views matching your XML IDs
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        EditText etReviewContent = findViewById(R.id.etReviewContent);
        Button btnSubmitReview = findViewById(R.id.btnSubmitReview);

        // Pre-populate fields if editing an existing review
        boolean isEditMode = reviewId != -1;
        if (isEditMode) {
            btnSubmitReview.setText(R.string.save_changes_button);
            loadExistingReview(ratingBar, etReviewContent);
        }

        btnSubmitReview.setOnClickListener(v -> {
            int rating = (int) ratingBar.getRating();
            String content = etReviewContent.getText().toString().trim();
            TextView reviewError = findViewById(R.id.reviewError);

            try {
                if (isEditMode) {
                    UpdateReviewRequest updateRequest = new UpdateReviewRequest(
                            reviewId,
                            movieId,
                            originalCreatedAt,
                            rating,
                            content
                    );
                    reviewService.updateReview(updateRequest);
                } else {
                    CreateReviewRequest createRequest = new CreateReviewRequest(
                            movieId,
                            rating,
                            content
                    );
                    reviewService.createReview(createRequest);
                }

                // Close this activity and return to MovieDetailsActivity
                finish();

            } catch (ReviewValidationException e) {
                // Highlight the content box if validation fails (e.g., empty text or invalid rating)
                etReviewContent.setError(e.getMessage());
                etReviewContent.requestFocus();
            } catch (AuthenticationException | AuthorizationException e) {
                reviewError.setText(e.getMessage());
                reviewError.setVisibility(View.VISIBLE);
            } catch (RuntimeException e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.review_submit_error, Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }

    private void loadExistingReview(RatingBar ratingBar, EditText etReviewContent) {
        List<ReviewInfo> reviews = reviewService.getAllReviewsByMovieId(movieId, accountId);
        for (ReviewInfo review : reviews) {
            if (review.getId() == reviewId) {
                ratingBar.setRating(review.getRating());
                etReviewContent.setText(review.getContent());
                originalCreatedAt = review.getCreatedAt();
                break;
            }
        }
    }
}
