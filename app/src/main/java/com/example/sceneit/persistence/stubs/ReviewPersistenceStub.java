package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.business.domain.entities.LikeType;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.dto.ParentReviewSummary;
import com.example.sceneit.persistence.dto.ReviewDetails;
import com.example.sceneit.persistence.dto.ReviewLike;
import com.example.sceneit.persistence.dto.ReviewWithParent;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReviewPersistenceStub implements ReviewPersistence {
    private final List<Review> reviews;
    private Long id;
    private final LikePersistenceStub likePersistence; //must be a stub to work
    private final AccountPersistenceStub accountPersistence;

    public ReviewPersistenceStub(LikePersistenceStub likePersistence, AccountPersistenceStub accountPersistence) {
        id = 0L;
        this.reviews = new ArrayList<>();
        this.likePersistence = likePersistence;
        this.accountPersistence = accountPersistence;
    }

    @Override
    public long addReview(Review review) {
        id++;
        reviews.add(review);
        Review persistedReview = new Review(id, review.getAccountId(), review.getParentReviewId(), review.getMovieId(), review.getCreatedAt(), review.getUpdatedAt(), review.getRating(), review.getContent());
        reviews.add(persistedReview);
        return id;
    }

    @Override
    public List<ReviewDetails> getReviewsByMovieID(Long movieID, Long accountID) {
        List<ReviewDetails> reviewDetails = new ArrayList<>();

        List<Like> likes = likePersistence.getLikes();
        List<Account> accounts = accountPersistence.getAccounts();
        for (int i = 0; i < reviews.size(); i++) {
            Review r = reviews.get(i);
            if (Objects.equals(r.getMovieId(), movieID)) {
                int likeCount = 0;
                int disLikeCount = 0;
                LikeType likeType = null;
                String nickname = "";
                boolean hasComments = false;
                for (int j = 0; j < likes.size(); j++) {
                    if(likes.get(j).getReviewId() == r.getId()) {
                        if(likes.get(j).getLikeType() == LikeType.LIKE) {
                            likeCount++;
                        }
                        else {
                            disLikeCount++;
                        }
                        if(accountID != null && likes.get(j).getAccountId() == accountID) {
                            likeType = likes.get(j).getLikeType();
                        }
                    }
                }
                for (int j = 0; j < accounts.size(); j++) {
                    if(accounts.get(j).getId() == r.getAccountId()) {
                        nickname = accounts.get(j).getNickname();
                    }
                }
                for (int j = 0; j < reviews.size(); j++) {
                    if(reviews.get(j).getParentReviewId() == r.getId()) {
                        hasComments = true;
                    }
                }
                ReviewDetails reviewDetail = new ReviewDetails(r.getId(), r.getAccountId(), nickname, r.getMovieId(), r.getCreatedAt(), r.getUpdatedAt(), r.getRating(), r.getContent(), likeCount, disLikeCount, likeType, hasComments);
                reviewDetails.add(reviewDetail);
            }
        }
        return  reviewDetails;
    }

    @Override
    public List<ReviewDetails> getCommentsByReviewID(Long reviewID, Long accountID) {
        List<ReviewDetails> reviewDetails = new ArrayList<>();

        List<Like> likes = likePersistence.getLikes();
        List<Account> accounts = accountPersistence.getAccounts();
        for (int i = 0; i < reviews.size(); i++) {
            Review r = reviews.get(i);
            if (Objects.equals(r.getParentReviewId(), reviewID)) {
                int likeCount = 0;
                int disLikeCount = 0;
                LikeType likeType = null;
                String nickname = "";
                boolean hasComments = false;
                for (int j = 0; j < likes.size(); j++) {
                    if(likes.get(j).getReviewId() == r.getId()) {
                        if(likes.get(j).getLikeType() == LikeType.LIKE) {
                            likeCount++;
                        }
                        else {
                            disLikeCount++;
                        }
                        if(accountID != null && likes.get(j).getAccountId() == accountID) {
                            likeType = likes.get(j).getLikeType();
                        }
                    }
                }
                for (int j = 0; j < accounts.size(); j++) {
                    if(accounts.get(j).getId() == r.getAccountId()) {
                        nickname = accounts.get(j).getNickname();
                    }
                }
                for (int j = 0; j < reviews.size(); j++) {
                    if(reviews.get(j).getParentReviewId() == r.getId()) {
                        hasComments = true;
                    }
                }
                ReviewDetails reviewDetail = new ReviewDetails(r.getId(), r.getAccountId(), nickname, r.getMovieId(), r.getCreatedAt(), r.getUpdatedAt(), r.getRating(), r.getContent(), likeCount, disLikeCount, likeType, hasComments);
                reviewDetails.add(reviewDetail);
            }
        }
        return  reviewDetails;
    }

    @Override
    public void updateReview(Review review) {
        for (int i = 0; i < reviews.size(); i++) {
            Review r = reviews.get(i);
            if (r.getId() == review.getId()) {
                reviews.set(i, review);
            }
        }
    }

    @Override
    public void deleteReview(long reviewId) {
        for (int i = 0; i < reviews.size(); i++) {
            Review r = reviews.get(i);
            if (r.getId() == reviewId) {
                reviews.remove(i);
                break;
            }
        }
    }

    @Override
    public Long getAuthorIdByReviewId(long reviewId) {
        return 0L;
    }

    @Override
    public ReviewLike getLikesByReviewID(Long reviewID, Long accountID) {
        ReviewLike reviewLike = null;
        List<Like> likes = likePersistence.getLikes();
        List<Account> accounts = accountPersistence.getAccounts();
        for (int i = 0; i < reviews.size(); i++) {
            Review r = reviews.get(i);
            if (Objects.equals(r.getAccountId(), accountID)) {
                int likeCount = 0;
                int disLikeCount = 0;
                LikeType likeType = null;
                for (int j = 0; j < likes.size(); j++) {
                    if(likes.get(j).getReviewId() == r.getId()) {
                        if(likes.get(j).getLikeType() == LikeType.LIKE) {
                            likeCount++;
                        }
                        else {
                            disLikeCount++;
                        }
                        if(likes.get(j).getAccountId() == accountID) {
                            likeType = likes.get(j).getLikeType();
                        }
                    }
                }
                reviewLike = new ReviewLike(likeCount, disLikeCount, likeType);
                break;
            }
        }
        return reviewLike;
    }

    @Override
    public List<ReviewWithParent> getReviewsByAccountID(Long accountID) {
        List<ReviewWithParent> reviewsWithParent = new ArrayList<>();

        List<Like> likes = likePersistence.getLikes();
        List<Account> accounts = accountPersistence.getAccounts();
        for (int i = 0; i < reviews.size(); i++) {
            Review r = reviews.get(i);
            if (Objects.equals(r.getAccountId(), accountID)) {
                int likeCount = 0;
                int disLikeCount = 0;
                LikeType likeType = null;
                String nickname = "";
                boolean hasComments = false;
                for (int j = 0; j < likes.size(); j++) {
                    if(likes.get(j).getReviewId() == r.getId()) {
                        if(likes.get(j).getLikeType() == LikeType.LIKE) {
                            likeCount++;
                        }
                        else {
                            disLikeCount++;
                        }
                        if(likes.get(j).getAccountId() == accountID) {
                            likeType = likes.get(j).getLikeType();
                        }
                    }
                }
                for (int j = 0; j < accounts.size(); j++) {
                    if(accounts.get(j).getId() == r.getAccountId()) {
                        nickname = accounts.get(j).getNickname();
                    }
                }
                for (int j = 0; j < reviews.size(); j++) {
                    if(reviews.get(j).getParentReviewId() == r.getId()) {
                        hasComments = true;
                    }
                }

                long parentReviewId = 0;
                long parentAuthorId = 0;
                String parentAuthorNickname = "";
                String parentContent = "";
                for(int j = 0; j < reviews.size(); j++) {
                    if(reviews.get(j).getId() == r.getParentReviewId()) {
                        parentReviewId = reviews.get(j).getId();
                        parentAuthorId = reviews.get(j).getAccountId();
                        for (int k = 0; k < accounts.size(); k++) {
                            if(accounts.get(k).getId() == parentAuthorId) {
                                parentAuthorNickname = accounts.get(j).getNickname();
                            }
                        }
                        parentContent = reviews.get(j).getContent();
                    }
                }
                ReviewDetails reviewDetails = new ReviewDetails(r.getId(), r.getAccountId(), nickname, r.getMovieId(), r.getCreatedAt(), r.getUpdatedAt(), r.getRating(), r.getContent(), likeCount, disLikeCount, likeType, hasComments);
                ParentReviewSummary parentReviewSummary = new ParentReviewSummary(parentReviewId, parentAuthorId, parentAuthorNickname, parentContent);
                ReviewWithParent reviewWithParent = new ReviewWithParent(reviewDetails, parentReviewSummary);
                reviewsWithParent.add(reviewWithParent);
            }
        }
        return reviewsWithParent;
    }

    @Override
    public ReviewDetails getReviewByID(Long reviewID, Long accountID) {
        ReviewDetails reviewDetail = null;

        List<Like> likes = likePersistence.getLikes();
        List<Account> accounts = accountPersistence.getAccounts();
        for (int i = 0; i < reviews.size(); i++) {
            Review r = reviews.get(i);
            if (Objects.equals(r.getId(), reviewID)) {
                int likeCount = 0;
                int disLikeCount = 0;
                LikeType likeType = null;
                String nickname = "";
                boolean hasComments = false;
                for (int j = 0; j < likes.size(); j++) {
                    if(likes.get(j).getReviewId() == r.getId()) {
                        if(likes.get(j).getLikeType() == LikeType.LIKE) {
                            likeCount++;
                        }
                        else {
                            disLikeCount++;
                        }
                        if(accountID != null && likes.get(j).getAccountId() == accountID) {
                            likeType = likes.get(j).getLikeType();
                        }
                    }
                }
                for (int j = 0; j < accounts.size(); j++) {
                    if(accounts.get(j).getId() == r.getAccountId()) {
                        nickname = accounts.get(j).getNickname();
                    }
                }
                for (int j = 0; j < reviews.size(); j++) {
                    if(reviews.get(j).getParentReviewId() == r.getId()) {
                        hasComments = true;
                    }
                }
                reviewDetail = new ReviewDetails(r.getId(), r.getAccountId(), nickname, r.getMovieId(), r.getCreatedAt(), r.getUpdatedAt(), r.getRating(), r.getContent(), likeCount, disLikeCount, likeType, hasComments);
                break;
            }
        }
        return reviewDetail;
    }
}
