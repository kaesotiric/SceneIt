package com.example.sceneit.presentation;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.sceneit.R;
import com.example.sceneit.business.services.account.dto.AccountInfo;
import com.example.sceneit.business.services.review.dto.ReviewInfo;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends ArrayAdapter<ReviewInfo> {
    private final AccountInfo currentAccount;
    private final OnReviewActionListener listener;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter
            .ofPattern("MMM d, yyyy", Locale.getDefault())
            .withZone(ZoneId.systemDefault());

    public interface OnReviewActionListener {
        void onEditReview(ReviewInfo review);
        void onDeleteReview(ReviewInfo review);
    }

    public ReviewAdapter(Context context, List<ReviewInfo> reviews, AccountInfo currentAccount, OnReviewActionListener listener) {
        super(context, 0, reviews);
        this.currentAccount = currentAccount;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_review, parent, false);
        }

        ReviewInfo review = getItem(position);

        TextView nicknameText = convertView.findViewById(R.id.nickname);
        RatingBar ratingBar = convertView.findViewById(R.id.starRating);
        TextView createdAtText = convertView.findViewById(R.id.createdAt);
        TextView updatedAtText = convertView.findViewById(R.id.updatedAt);
        TextView contentText = convertView.findViewById(R.id.reviewContent);
        LinearLayout ownerActions = convertView.findViewById(R.id.ownerActionsLayout);
        Button btnEdit = convertView.findViewById(R.id.editReview);
        Button btnDelete = convertView.findViewById(R.id.deleteReview);

        if (review != null) {
            nicknameText.setText(review.getAuthorNickname());
            ratingBar.setRating(review.getRating());
            contentText.setText(review.getContent());

            // Display createdAt
            Instant created = review.getCreatedAt();
            if (created != null) {
                createdAtText.setText(dateFormatter.format(created));
            } else {
                createdAtText.setText("");
            }

            // Display updatedAt only if it exists and differs from createdAt
            Instant updated = review.getUpdatedAt();
            if (updated != null && !updated.equals(created)) {
                String formattedDate = dateFormatter.format(updated);
                updatedAtText.setText(getContext().getString(R.string.review_edited_format, formattedDate));
                updatedAtText.setVisibility(View.VISIBLE);
            } else {
                updatedAtText.setVisibility(View.GONE);
            }

            // Check if the logged-in user owns this review
            boolean isOwner = currentAccount != null && currentAccount.getId() == review.getAccountId();

            if (isOwner) {
                ownerActions.setVisibility(View.VISIBLE);
                btnEdit.setOnClickListener(v -> listener.onEditReview(review));
                btnDelete.setOnClickListener(v -> listener.onDeleteReview(review));
            } else {
                // Always reset visibility to GONE because GridView recycles item views
                ownerActions.setVisibility(View.GONE);
            }
        }

        return convertView;
    }
}
