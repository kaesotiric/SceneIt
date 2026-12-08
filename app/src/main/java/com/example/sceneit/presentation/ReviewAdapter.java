package com.example.sceneit.presentation;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.sceneit.R;
import com.example.sceneit.business.domain.entities.LikeType;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.persistence.PersistenceException;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends ArrayAdapter<ReviewInfo> {
    private final MovieDetailsActivity activity;
    private final AccountInfo currentAccount;
    private final OnReviewActionListener listener;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter
            .ofPattern("MMM d, yyyy", Locale.getDefault())
            .withZone(ZoneId.systemDefault());

    private final ReviewService reviewService;

    public interface OnReviewActionListener {
        void onEditReview(ReviewInfo review);
        void onDeleteReview(ReviewInfo review);
    }

    public ReviewAdapter(MovieDetailsActivity activity, List<ReviewInfo> reviews, AccountInfo currentAccount, OnReviewActionListener listener, ReviewService reviewService) {
        super(activity, 0, reviews);
        this.activity = activity;
        this.currentAccount = currentAccount;
        this.listener = listener;
        this.reviewService = reviewService;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_review, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        }
        else {
            holder = (ViewHolder) convertView.getTag();
        }

        ReviewInfo review = getItem(position);

        if (review != null) {
            holder.nicknameText.setText(review.getAuthorNickname());
            if(review.getRating() == 0) {
                holder.ratingBar.setVisibility(View.GONE); // Don't want rating showing for comments
            }
            else {
                holder.ratingBar.setVisibility(View.VISIBLE);
                holder.ratingBar.setRating(review.getRating());
            }
            holder.contentText.setText(review.getContent());

            // Display createdAt
            Instant created = review.getCreatedAt();
            if (created != null) {
                holder.createdAtText.setText(dateFormatter.format(created));
            } else {
                holder.createdAtText.setText("");
            }

            // Display updatedAt only if it exists and differs from createdAt
            Instant updated = review.getUpdatedAt();
            if (updated != null && !updated.equals(created)) {
                String formattedDate = dateFormatter.format(updated);
                holder.updatedAtText.setText(getContext().getString(R.string.review_edited_format, formattedDate));
                holder.updatedAtText.setVisibility(View.VISIBLE);
            } else {
                holder.updatedAtText.setVisibility(View.GONE);
            }

            if(currentAccount == null) {
                holder.likeText.setVisibility(View.VISIBLE);
                holder.likeNumber.setText(String.valueOf(review.getLikes()));
                holder.dislikeNumber.setText(String.valueOf(review.getDislikes()));
                holder.btnLike.setImageResource(R.drawable.ic_thumb_up_off);
                holder.btnDislike.setImageResource(R.drawable.ic_thumb_down_off);
                holder.btnLike.setOnClickListener(v -> activity.startActivity(new Intent(activity, SignInActivity.class)));
                holder.btnDislike.setOnClickListener(v -> activity.startActivity(new Intent(activity, SignInActivity.class)));
            }
            else {
                holder.likeText.setVisibility(View.GONE);
                showLikes(review, holder.btnLike, holder.likeNumber, holder.btnDislike, holder.dislikeNumber);
            }

            // Check if the logged-in user owns this review
            boolean isOwner = currentAccount != null && currentAccount.getId() == review.getAccountId();

            if (isOwner) {
                holder.ownerActions.setVisibility(View.VISIBLE);
                holder.btnEdit.setOnClickListener(v -> listener.onEditReview(review));
                holder.btnDelete.setOnClickListener(v -> listener.onDeleteReview(review));
            } else {
                // Always reset visibility to GONE because GridView recycles item views
                holder.ownerActions.setVisibility(View.GONE);
            }

            if(currentAccount == null) {
                holder.btnCreateComment.setText(R.string.comment_sign_in);
                holder.btnCreateComment.setOnClickListener(v ->
                        activity.startActivity(new Intent(activity, SignInActivity.class)));
            }
            else {
                holder.btnCreateComment.setText(R.string.comment_button);
                holder.btnCreateComment.setOnClickListener(v -> {
                    Intent intent = new Intent(activity, CreateCommentActivity.class);
                    intent.putExtra(CreateCommentActivity.EXTRA_PARENT_ID, review.getId());
                    activity.startActivity(intent);
                });
            }
            holder.commentContainer.removeAllViews();
            holder.commentContainer.setVisibility(View.GONE);

            if (review.hasComments()) {
                holder.btnShowComments.setVisibility(View.VISIBLE);
                holder.btnShowComments.setText(R.string.show_comment_button);

                holder.btnShowComments.setOnClickListener(v -> {
                    if (holder.commentContainer.getVisibility() == View.VISIBLE) {
                        holder.commentContainer.setVisibility(View.GONE);
                        holder.btnShowComments.setText(R.string.show_comment_button);
                    } else {
                        loadCommentsIntoContainer(review, holder.commentContainer);
                        holder.commentContainer.setVisibility(View.VISIBLE);
                        holder.btnShowComments.setText(R.string.hide_comment_button);
                    }
                    parent.requestLayout();
                });
            } else {
                holder.btnShowComments.setVisibility(View.GONE);
            }

        }

        return convertView;
    }

    private void showLikes(ReviewInfo review, ImageButton btnLike, TextView likeNumber, ImageButton btnDislike, TextView dislikeNumber) {
        try {
            likeNumber.setText(String.valueOf(review.getLikes()));
            dislikeNumber.setText(String.valueOf(review.getDislikes()));

            LikeType currentType = review.getLikeType();
            btnLike.setImageResource(currentType == LikeType.LIKE ? R.drawable.ic_thumb_up : R.drawable.ic_thumb_up_off);
            btnDislike.setImageResource(currentType == LikeType.DISLIKE ? R.drawable.ic_thumb_down : R.drawable.ic_thumb_down_off);

            btnLike.setOnClickListener(v -> {
                ReviewInfo updated = (currentType == LikeType.LIKE)
                        ? reviewService.deleteLikeOrDislike(review.getId())
                        : reviewService.likeOrDislikeReview(review.getId(), LikeType.LIKE);
                replaceReviewInAdapter(review, updated);
                showLikes(updated, btnLike, likeNumber, btnDislike, dislikeNumber);
            });

            btnDislike.setOnClickListener(v -> {
                ReviewInfo updated = (currentType == LikeType.DISLIKE)
                        ? reviewService.deleteLikeOrDislike(review.getId())
                        : reviewService.likeOrDislikeReview(review.getId(), LikeType.DISLIKE);
                replaceReviewInAdapter(review, updated);
                showLikes(updated, btnLike, likeNumber, btnDislike, dislikeNumber);
            });
        } catch (PersistenceException e) {
            Toast.makeText(this.getContext(), R.string.like_load_error, Toast.LENGTH_LONG).show();
        }
    }

    private void replaceReviewInAdapter(ReviewInfo oldReview, ReviewInfo updatedReview) {
        int index = getPosition(oldReview);
        if (index >= 0) {
            remove(oldReview);
            insert(updatedReview, index);
        }
    }

    private void loadCommentsIntoContainer(ReviewInfo review, LinearLayout commentContainer) {
        commentContainer.removeAllViews();
        List<ReviewInfo> comments = reviewService.getAllCommentsUnderReviewById(review.getId());

        if (comments.isEmpty()) {
            commentContainer.setVisibility(View.GONE);
            return;
        }

        ReviewAdapter.OnReviewActionListener commentListener = new CommentActionHandler(
                activity,
                review.getId(),
                reviewService,
                () -> loadCommentsIntoContainer(review, commentContainer)
        );

        ReviewAdapter commentAdapter = new ReviewAdapter(
                activity,
                comments,
                currentAccount,
                commentListener,
                reviewService
        );

        for (int i = 0; i < commentAdapter.getCount(); i++) {
            View commentView = commentAdapter.getView(i, null, commentContainer);
            commentContainer.addView(commentView);
        }
    }


    //Allows for smoother scrolling
    private static class ViewHolder {
        final TextView nicknameText;
        final RatingBar ratingBar;
        final TextView createdAtText;
        final TextView updatedAtText;
        final TextView contentText;
        final LinearLayout ownerActions;
        final ImageButton btnLike;
        final TextView likeNumber;
        final ImageButton btnDislike;
        final TextView dislikeNumber;
        final TextView likeText;
        final Button btnEdit;
        final Button btnDelete;
        final Button btnCreateComment;
        final Button btnShowComments;
        final LinearLayout commentContainer;

        ViewHolder(View view) {
            nicknameText = view.findViewById(R.id.nickname);
            ratingBar = view.findViewById(R.id.starRating);
            createdAtText = view.findViewById(R.id.createdAt);
            updatedAtText = view.findViewById(R.id.updatedAt);
            contentText = view.findViewById(R.id.reviewContent);
            ownerActions = view.findViewById(R.id.ownerActionsLayout);
            btnLike = view.findViewById(R.id.btnLike);
            likeNumber = view.findViewById(R.id.likeNumber);
            btnDislike = view.findViewById(R.id.btnDislike);
            dislikeNumber = view.findViewById(R.id.dislikeNumber);
            likeText = view.findViewById(R.id.likeText);
            btnEdit = view.findViewById(R.id.editReview);
            btnDelete = view.findViewById(R.id.deleteReview);
            btnCreateComment = view.findViewById(R.id.createComment);
            btnShowComments = view.findViewById(R.id.showComment);
            commentContainer = view.findViewById(R.id.commentContainer);
        }
    }
}