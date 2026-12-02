package com.example.sceneit.business.services.review;

import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.business.domain.entities.LikeType;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.domain.validators.ReviewValidators;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.exceptions.AuthorizationException;
import com.example.sceneit.business.services.review.dto.CreateReviewRequest;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.services.review.dto.UpdateReviewRequest;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.dto.ReviewDetails;
import com.example.sceneit.persistence.dto.ReviewLike;
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class that provides review-related operations, including review creation, modification, etc.
 */
public class ReviewService {

    private final ReviewPersistence reviewPersistence;
    private final LikePersistence likePersistence;
    private final Clock clock; // recommended way to construct: Clock.systemUTC();
    private final SessionManager sessionManager;

    /**
     * Constructs an ReviewService instance
     *
     * @param reviewPersistence ReviewPersistence interface dependency, must not be null.
     * @param likePersistence LikePersistence interface dependency, must not be null.
     * @param clock A clock providing access to the current instant, date and time using a time-zone, must not be null.
     * @param sessionManager the session manager to provide info for current user, must not be null.
     * @see Clock
     */
    public ReviewService(ReviewPersistence reviewPersistence, LikePersistence likePersistence,
                         Clock clock, SessionManager sessionManager) {
        //need to add like persistence
        this.reviewPersistence = reviewPersistence;
        this.likePersistence = likePersistence;
        this.clock = clock;
        this.sessionManager = sessionManager;
    }

    /**
     * Allows a user to create a review for a movie.
     * @param createReviewRequest dto that carries required information from ui layer, or frontend.
     * @throws com.example.sceneit.business.exceptions.AuthenticationException if user not logged in
     * @throws com.example.sceneit.business.domain.ReviewValidationException if input invalid
     */
    public ReviewInfo createReview(CreateReviewRequest createReviewRequest){

        // get current user logged in, require that there must be a user logged in
        AccountInfo currentAccount = sessionManager.getRequiredCurrentAccount();

        ReviewValidators.validateRating(createReviewRequest.getRating());
        ReviewValidators.validateContent(createReviewRequest.getContent());

        Instant createdAt = clock.instant(); // get current instant
        Review review = new Review(null, currentAccount.getId(), null,
                createReviewRequest.getMovieId(), createdAt, null, createReviewRequest.getRating(),
                createReviewRequest.getContent());
        long reviewId = reviewPersistence.addReview(review);

        return new ReviewInfo(reviewId, currentAccount.getId(), currentAccount.getNickname(),
                review.getMovieId(), review.getCreatedAt(), review.getUpdatedAt(), review.getRating(), review.getContent(), 0, 0, null);
        //likes/dislikes 0 as review was just created
    }

    /**
     * Allows a user to modify one of their reviews.
     * @param updateReviewRequest dto that carries required information from ui layer, or frontend.
     * @throws com.example.sceneit.business.exceptions.AuthenticationException if user not logged in
     * @throws AuthorizationException if current user is not the author to the review
     * @throws com.example.sceneit.business.domain.ReviewValidationException if input invalid
     */
    public ReviewInfo updateReview(UpdateReviewRequest updateReviewRequest){

        // get current user logged in, require that there must be a user logged in
        AccountInfo currentAccount = sessionManager.getRequiredCurrentAccount();

        Long authorId = reviewPersistence.getAuthorIdByReviewId(updateReviewRequest.getReviewId());

        if(authorId == null){
            throw new ReviewNotFoundException("The specified review could not be found");
        }

        if(currentAccount.getId() != authorId){
            throw new AuthorizationException("Current user does not have permission to modify this review");
        }

        ReviewValidators.validateRating(updateReviewRequest.getRating());
        ReviewValidators.validateContent(updateReviewRequest.getContent());

        Instant updatedAt = clock.instant(); // get current instant
        if(updatedAt.isBefore(updateReviewRequest.getCreatedAt())){
            throw new InvalidReviewTimestampException("Review update time cannot be before its creation time");
        }

        Review review = new Review(updateReviewRequest.getReviewId(), currentAccount.getId(), null, updateReviewRequest.getMovieId(),
                updateReviewRequest.getCreatedAt(), updatedAt, updateReviewRequest.getRating(), updateReviewRequest.getContent());
        reviewPersistence.updateReview(review);
        ReviewLike reviewLike = reviewPersistence.getLikesByReviewID(review.getId(), review.getAccountId());

        return new ReviewInfo(review.getId(), currentAccount.getId(), currentAccount.getNickname(),
                review.getMovieId(), review.getCreatedAt(), review.getUpdatedAt(), review.getRating(), review.getContent(),
                (reviewLike == null ? 0 : reviewLike.getLikes()), (reviewLike == null ? 0 : reviewLike.getDislikes()),
                (reviewLike == null ? null : reviewLike.getLikeType()));

    }

    /**
     * Retrieves a list of reviews that belong to a single movie.
     * @param movieId the unique movie id representing what movie's reviews to retrieve
     * @return a list of reviews of a movie
     */
    public List<ReviewInfo> getAllReviewsByMovieId(long movieId){

        // get the current user's id
        // not using the required one since unlogged in user should also be able to view the reviews under a movie
        AccountInfo accountInfo = sessionManager.getCurrentAccount();
        Long accountId = accountInfo == null ? null : accountInfo.getId();

        List<ReviewDetails> reviewsDetails = reviewPersistence.getReviewsByMovieID(movieId, accountId);

        return convertReviewDetailsToReviewInfo(reviewsDetails);
    }

    /**
     * Deletes a specific review when the current logged in user is the author to the review.
     * @throws ReviewNotFoundException when the specified review could not be found
     * @throws com.example.sceneit.business.exceptions.AuthenticationException when not user is logged in
     * @throws AuthorizationException when the current user is not the author
     * @param reviewId the id of the review to be deleted.
     */
    public void deleteReview(long reviewId){

        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        Long authorId = reviewPersistence.getAuthorIdByReviewId(reviewId);

        if(authorId == null){
            throw new ReviewNotFoundException("The specified review could not be found");
        }

        if(accountInfo.getId() != authorId){
            throw new AuthorizationException("Current user does not have permission to delete the review");
        }

        reviewPersistence.deleteReview(reviewId);
    }

    /**
     * Allows user to interact with a review by like/dislike the review (including comments).<br/>
     * @param reviewId the review's id
     * @param likeType the type of the like (like/dislike), must not be null; if meant to delete interaction, call ReviewService::deleteLikeOrDislike()
     */
    public void likeOrDislikeReview(long reviewId, LikeType likeType){

        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        if(likeType == null){
            throw new InvalidReviewInteractionException("Unexpected review interaction type, must be either like or dislike, but is null");
        }

        likePersistence.addUpdateLike(new Like(reviewId, accountInfo.getId(), likeType));
    }

    /**
     * Deletes a like/dsilike interaction.
     * @param reviewId the id of the target review that we want to delete like/dislike interaction
     */
    public void deleteLikeOrDislike(long reviewId){

        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        likePersistence.deleteLike(accountInfo.getId(), reviewId);
    }

    /**
     * Retrieves all the comments under a specified review by review id
     * @param reviewId the id of the review which the user wants to check the comments
     */
    public List<ReviewInfo> getAllCommentsUnderReviewById(long reviewId){

        // allow user to check the comments under a review even if the user not logged in
        // if the user didn't log in, then expected no review interactions (likes/dislikes status)
        AccountInfo accountInfo = sessionManager.getCurrentAccount();
        Long accountId = accountInfo == null ? null : accountInfo.getId();

        // get all details of comments under a review
        List<ReviewDetails> reviewDetails = reviewPersistence.getCommentsByReviewID(reviewId, accountId);

        return convertReviewDetailsToReviewInfo(reviewDetails);
    }

    /**
     * Retrieves all reviews made by the current logged in user.
     * @return a list of reviews' information made by the current logged in user
     */
    public List<ReviewInfo> getAllReviewsByAccountId(){

        // require current user to log in
        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        List<ReviewDetails> reviewDetails = reviewPersistence.getReviewsByAccountID(accountInfo.getId());

        return convertReviewDetailsToReviewInfo(reviewDetails);
    }

    public ReviewPersistence getReviewPersistence() {
        return reviewPersistence;
    }

    // =================================== Private Helper Methods ===================================

    /**
     * Converts the ReviewDetails class to ReviewInfo class
     * @param reviews the list of ReviewDetails
     * @return the list of ReviewInfo
     */
    private List<ReviewInfo> convertReviewDetailsToReviewInfo(List<ReviewDetails> reviews){
        List<ReviewInfo> result = new ArrayList<>();
        reviews.forEach((review) -> result.add(new ReviewInfo(review.getId(),
                review.getAccountId(), review.getAuthorNickname(), review.getMovieId(),
                review.getCreatedAt(), review.getUpdatedAt(), review.getRating(), review.getContent(),
                review.getLikes(), review.getDislikes(), review.getLikeType())));
        return result;
    }

}
