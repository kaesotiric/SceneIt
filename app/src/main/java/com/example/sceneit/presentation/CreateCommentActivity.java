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
import com.example.sceneit.business.services.review.dto.CreateCommentRequest;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.services.review.dto.UpdateRequest;

import java.util.List;

public class CreateCommentActivity extends AppCompatActivity {
    public static final String EXTRA_PARENT_ID = "parentId";
    public static final String EXTRA_REVIEW_ID = "reviewId";

    private long parentId;
    private long reviewId;
    private ReviewService reviewService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_review);

        parentId = getIntent().getLongExtra(EXTRA_PARENT_ID, -1);
        reviewId = getIntent().getLongExtra(EXTRA_REVIEW_ID, -1);

        if (parentId == -1) {
            finish();
            return;
        }

        reviewService = Services.getReviewService(this);

        TextView writeReview = findViewById(R.id.writeReview);
        TextView ratingText = findViewById(R.id.ratingText);
        RatingBar ratingBar = findViewById(R.id.ratingBar);
        EditText etReviewContent = findViewById(R.id.etReviewContent);
        Button btnSubmitReview = findViewById(R.id.btnSubmitReview);
        writeReview.setText(R.string.write_comment);
        ratingText.setVisibility(View.GONE);
        etReviewContent.setHint(R.string.comment_content_hint);
        btnSubmitReview.setText(R.string.submit_comment); // Changes text to post comment

        if (ratingBar != null) { // Hides rating bar since comment don't use it
            ratingBar.setVisibility(View.GONE);
        }

        // Pre-populate fields if editing an existing review
        boolean isEditMode = reviewId != -1;
        if (isEditMode) {
            btnSubmitReview.setText(R.string.save_changes_button);
            loadExistingComment(etReviewContent);
        }

        btnSubmitReview.setOnClickListener(v -> {
            String content = etReviewContent.getText().toString().trim();
            TextView reviewError = findViewById(R.id.reviewError);

            try {
                if (isEditMode) {
                    UpdateRequest updateRequest = new UpdateRequest(
                            reviewId,
                            0,
                            content
                    );
                    reviewService.updateComment(updateRequest);
                } else {
                    CreateCommentRequest createRequest = new CreateCommentRequest(
                            parentId,
                            content
                    );
                    reviewService.createComment(createRequest);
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
                    Toast.makeText(this, R.string.comment_submit_error, Toast.LENGTH_LONG).show();
                    finish();
                });
            }
        });
    }

    private void loadExistingComment(EditText etReviewContent) {
        List<ReviewInfo> reviews = reviewService.getAllCommentsUnderReviewById(parentId);
        for (ReviewInfo review : reviews) {
            if (review.getId() == reviewId) {
                etReviewContent.setText(review.getContent());
                break;
            }
        }
    }
}
