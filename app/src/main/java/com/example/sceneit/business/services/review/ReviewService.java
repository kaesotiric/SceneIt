package com.example.sceneit.business.services.review;

import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.business.domain.entities.LikeType;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.domain.validators.ReviewValidators;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.exceptions.AuthorizationException;
import com.example.sceneit.business.services.review.dto.CreateCommentRequest;
import com.example.sceneit.business.services.review.dto.CreateReviewRequest;
import com.example.sceneit.business.services.review.dto.ParentReviewInfo;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.services.review.dto.ReviewInfoWithParent;
import com.example.sceneit.business.services.review.dto.UpdateRequest;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.dto.ParentReviewSummary;
import com.example.sceneit.persistence.dto.ReviewDetails;
import com.example.sceneit.persistence.dto.ReviewWithParent;
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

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
     * @param likePersistence   LikePersistence interface dependency, must not be null.
     * @param clock             A clock providing access to the current instant, date and time using a time-zone, must not be null.
     * @param sessionManager    the session manager to provide info for current user, must not be null.
     * @see Clock
     */
    public ReviewService(ReviewPersistence reviewPersistence, LikePersistence likePersistence,
                         Clock clock, SessionManager sessionManager) {
        this.reviewPersistence = reviewPersistence;
        this.likePersistence = likePersistence;
        this.clock = clock;
        this.sessionManager = sessionManager;
    }

    /**
     * Allows a user to create a review for a movie.
     *
     * @param createReviewRequest dto that carries required information from ui layer, or frontend.
     * @throws com.example.sceneit.business.exceptions.AuthenticationException if user not logged in
     * @throws com.example.sceneit.business.domain.ReviewValidationException   if input invalid
     */
    public ReviewInfo createReview(CreateReviewRequest createReviewRequest) {

        // get current user logged in, require that there must be a user logged in
        AccountInfo currentAccount = sessionManager.getRequiredCurrentAccount();

        ReviewValidators.validateRating(createReviewRequest.getRating());
        ReviewValidators.validateContent(createReviewRequest.getContent());

        Instant createdAt = clock.instant(); // get current instant
        Review review = new Review(null, currentAccount.getId(), null,
                createReviewRequest.getMovieId(), createdAt, null, createReviewRequest.getRating(),
                createReviewRequest.getContent());
        long reviewId = reviewPersistence.addReview(review);

        // likes/dislikes 0 as review was just created
        // also, there shouldn't be any comments when review was just created
        return new ReviewInfo(reviewId, currentAccount.getId(), currentAccount.getNickname(),
                review.getMovieId(), review.getCreatedAt(), review.getUpdatedAt(),
                review.getRating(), review.getContent(), 0, 0, null, false);
    }

    /**
     * Allows a user to create a comment for a review.
     * @param createCommentRequest dto that carries required information from ui layer, or frontend.
     * @throws com.example.sceneit.business.exceptions.AuthenticationException if user not logged in
     * @throws com.example.sceneit.business.domain.ReviewValidationException if input invalid
     */
    public ReviewInfo createComment(CreateCommentRequest createCommentRequest){

        // get current user logged in, require that there must be a user logged in
        AccountInfo currentAccount = sessionManager.getRequiredCurrentAccount();

        ReviewValidators.validateContent(createCommentRequest.getContent());

        Instant createdAt = clock.instant(); // get current instant
        Review review = new Review(null, currentAccount.getId(), createCommentRequest.getReviewId(),
                null, createdAt, null, null,
                createCommentRequest.getContent());
        long reviewId = reviewPersistence.addReview(review);

        // likes/dislikes 0 as comment was just created
        // also, there shouldn't be any comments when comment was just created
        return new ReviewInfo(reviewId, currentAccount.getId(), currentAccount.getNickname(),
                review.getMovieId(), review.getCreatedAt(), review.getUpdatedAt(),
                null, review.getContent(), 0, 0, null, false);
    }

    /**
     * Allows a user to modify one of their reviews.
     * @param updateRequest dto that carries required information from ui layer, or frontend.
     * @throws com.example.sceneit.business.exceptions.AuthenticationException if user not logged in
     * @throws AuthorizationException                                          if current user is not the author to the review
     * @throws com.example.sceneit.business.domain.ReviewValidationException   if input invalid
     */
    public ReviewInfo updateReview(UpdateRequest updateRequest){

        // get current user logged in, require that there must be a user logged in
        AccountInfo currentAccount = sessionManager.getRequiredCurrentAccount();

        ReviewDetails review = reviewPersistence.getReviewByID(updateRequest.getReviewId(), currentAccount.getId());

        if (review == null) {
            throw new ReviewNotFoundException("The specified review could not be found");
        }

        if (currentAccount.getId() != review.getAccountId()) {
            throw new AuthorizationException("Current user does not have permission to modify this review");
        }

        ReviewValidators.validateRating(updateRequest.getRating());
        ReviewValidators.validateContent(updateRequest.getContent());

        Instant updatedAt = clock.instant(); // get current instant
        if (updatedAt.isBefore(review.getCreatedAt())) {
            throw new InvalidReviewTimestampException("Review update time cannot be before its creation time");
        }

        Review updated = new Review(updateRequest.getReviewId(), currentAccount.getId(), null, review.getMovieId(),
                review.getCreatedAt(), updatedAt, updateRequest.getRating(), updateRequest.getContent());
        reviewPersistence.updateReview(updated);

        // during development, now we need more information to construct ReviewInfo
        // so now we couldn't just use the original immutable fields + updated data to construct ReviewInfo
        // therefore, we need an extra query to get all queries
        ReviewDetails result = reviewPersistence.getReviewByID(updateRequest.getReviewId(), currentAccount.getId());

        if (result == null) {
            throw new ReviewNotFoundException("The updated review cannot be found");
        }

        return convertReviewDetailsToReviewInfo(result);
    }

    /**
     * Allows a user to modify one of their comments.
     * @param updateRequest dto that carries required information from ui layer, or frontend.
     * @throws com.example.sceneit.business.exceptions.AuthenticationException if user not logged in
     * @throws AuthorizationException if current user is not the author to the comment
     * @throws com.example.sceneit.business.domain.ReviewValidationException if input invalid
     */
    public ReviewInfo updateComment(UpdateRequest updateRequest){

        // get current user logged in, require that there must be a user logged in
        AccountInfo currentAccount = sessionManager.getRequiredCurrentAccount();

        ReviewDetails comment = reviewPersistence.getReviewByID(updateRequest.getReviewId(), currentAccount.getId());

        if(comment == null){
            throw new ReviewNotFoundException("The specified comment could not be found");
        }

        if(currentAccount.getId() != comment.getAccountId()){
            throw new AuthorizationException("Current user does not have permission to modify this comment");
        }

        // no need to check rating as it isn't used
        ReviewValidators.validateContent(updateRequest.getContent());

        Instant updatedAt = clock.instant(); // get current instant
        if(updatedAt.isBefore(comment.getCreatedAt())){
            throw new InvalidReviewTimestampException("Comment update time cannot be before its creation time");
        }

        Review updated = new Review(updateRequest.getReviewId(), currentAccount.getId(), null, comment.getMovieId(),
                comment.getCreatedAt(), updatedAt, null, updateRequest.getContent());
        reviewPersistence.updateReview(updated);

        // during development, now we need more information to construct ReviewInfo
        // so now we couldn't just use the original immutable fields + updated data to construct ReviewInfo
        // therefore, we need an extra query to get all queries
        ReviewDetails result = reviewPersistence.getReviewByID(updateRequest.getReviewId(), currentAccount.getId());

        if(result == null){
            throw new ReviewNotFoundException("The updated comment cannot be found");
        }

        return convertReviewDetailsToReviewInfo(result);
    }

    /**
     * Retrieves a list of reviews that belong to a single movie.
     *
     * @param movieId the unique movie id representing what movie's reviews to retrieve
     * @return a list of reviews of a movie
     */
    public List<ReviewInfo> getAllReviewsByMovieId(long movieId) {

        // get the current user's id
        // not using the required one since unlogged in user should also be able to view the reviews under a movie
        AccountInfo accountInfo = sessionManager.getCurrentAccount();
        Long accountId = accountInfo == null ? null : accountInfo.getId();

        List<ReviewDetails> reviewsDetails = reviewPersistence.getReviewsByMovieID(movieId, accountId);

        return convertList(reviewsDetails, this::convertReviewDetailsToReviewInfo);
    }

    /**
     * Deletes a specific review when the current logged in user is the author to the review.
     *
     * @param reviewId the id of the review to be deleted.
     * @throws ReviewNotFoundException                                         when the specified review could not be found
     * @throws com.example.sceneit.business.exceptions.AuthenticationException when not user is logged in
     * @throws AuthorizationException                                          when the current user is not the author
     */
    public void deleteReview(long reviewId) {

        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        Long authorId = reviewPersistence.getAuthorIdByReviewId(reviewId);

        if (authorId == null) {
            throw new ReviewNotFoundException("The specified review could not be found");
        }

        if (accountInfo.getId() != authorId) {
            throw new AuthorizationException("Current user does not have permission to delete the review");
        }

        reviewPersistence.deleteReview(reviewId);
    }

    /**
     * Allows user to interact with a review by like/dislike the review (including comments).<br/>
     *
     * @param reviewId the review's id
     * @param likeType the type of the like (like/dislike), must not be null; if meant to delete interaction, call ReviewService::deleteLikeOrDislike()
     * @return a {@link ReviewInfo} instance that contains the updated version of the review
     */
    public ReviewInfo likeOrDislikeReview(long reviewId, LikeType likeType) {

        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        if (likeType == null) {
            throw new InvalidReviewInteractionException("Unexpected review interaction type, must be either like or dislike, but is null");
        }

        likePersistence.addUpdateLike(new Like(reviewId, accountInfo.getId(), likeType));

        ReviewDetails updated = reviewPersistence.getReviewByID(reviewId, accountInfo.getId());

        if (updated == null) {
            throw new ReviewNotFoundException("The updated review could not be found");
        }

        return convertReviewDetailsToReviewInfo(updated);
    }

    /**
     * Deletes a like/dsilike interaction.
     *
     * @param reviewId the id of the target review that we want to delete like/dislike interaction
     * @return a {@link ReviewInfo} instance that contains the updated version of the review
     */
    public ReviewInfo deleteLikeOrDislike(long reviewId) {

        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        likePersistence.deleteLike(accountInfo.getId(), reviewId);

        ReviewDetails updated = reviewPersistence.getReviewByID(reviewId, accountInfo.getId());

        if (updated == null) {
            throw new ReviewNotFoundException("The updated review could not be found");
        }

        return convertReviewDetailsToReviewInfo(updated);
    }

    /**
     * Retrieves all the comments under a specified review by review id
     *
     * @param reviewId the id of the review which the user wants to check the comments
     */
    public List<ReviewInfo> getAllCommentsUnderReviewById(long reviewId) {

        // allow user to check the comments under a review even if the user not logged in
        // if the user didn't log in, then expected no review interactions (likes/dislikes status)
        AccountInfo accountInfo = sessionManager.getCurrentAccount();
        Long accountId = accountInfo == null ? null : accountInfo.getId();

        // get all details of comments under a review
        List<ReviewDetails> reviewDetails = reviewPersistence.getCommentsByReviewID(reviewId, accountId);

        return convertList(reviewDetails, this::convertReviewDetailsToReviewInfo);
    }

    /**
     * Retrieves all reviews made by the current logged in user.
     *
     * @return a list of reviews' information made by the current logged in user
     */
    public List<ReviewInfoWithParent> getAllReviewsByAccountId() {

        // require current user to log in
        AccountInfo accountInfo = sessionManager.getRequiredCurrentAccount();

        List<ReviewWithParent> allReviews = reviewPersistence.getReviewsByAccountID(accountInfo.getId());

        return convertList(allReviews, this::convertReviewWithParentTpReviewInfoWithParent);
    }

    /**
     * Retrieves all reviews made by the current logged in user, most liked first.
     * Posts with the same number of likes keep their newest first order.
     *
     * @return the user's reviews and replies sorted by likes
     */
    public List<ReviewInfoWithParent> getAllReviewsByAccountIdMostLiked() {
        List<ReviewInfoWithParent> posts = new ArrayList<>(getAllReviewsByAccountId());

        // b before a puts the bigger like count first
        posts.sort((a, b) -> Integer.compare(b.getReviewInfo().getLikes(), a.getReviewInfo().getLikes()));
        return posts;

    }

    public ReviewPersistence getReviewPersistence() {
        return reviewPersistence;
    }
    public LikePersistence getLikePersistence() {return likePersistence;}

    // =================================== Private Helper Methods ===================================

    /**
     * Converts a certain type of list to another type of list.<br/>
     * This looks like a common util method for converting, but I don't think anywhere other than here needs this logic.<br/>
     * So I'm putting this here for now, if later other parts of code needs this logic then extract it into utils/<br/>
     *
     * @param parm   the target list to be converted
     * @param mapper the mapping function
     * @param <T>    the generics the target list should have
     * @param <R>    the generics the returned list should have
     * @return The converted list
     */
    private <T, R> List<R> convertList(List<T> parm, Function<T, R> mapper) {
        // could use parm.stream().map(mapper).toList(), but it gives me an error saying that it requires API 34
        // so to be on the safe side, I'm converting the data manually in a loop
        List<R> result = new ArrayList<>();
        for (T p : parm) {
            result.add(mapper.apply(p));
        }
        return result;
    }

    private ReviewInfo convertReviewDetailsToReviewInfo(ReviewDetails review) {
        return new ReviewInfo(review.getId(), review.getAccountId(), review.getAuthorNickname(), review.getMovieId(),
                review.getCreatedAt(), review.getUpdatedAt(), review.getRating(), review.getContent(),
                review.getLikes(), review.getDislikes(), review.getLikeType(), review.hasComments());
    }

    private ParentReviewInfo convertParentReviewSummaryToParentReviewInfo(ParentReviewSummary review) {
        // a review has no parent, and only a reply does.
        if (review == null) {
            return null;
        }
        return new ParentReviewInfo(review.getReviewId(), review.getAuthorId(), review.getAuthorNickname(), review.getContent());
    }

    private ReviewInfoWithParent convertReviewWithParentTpReviewInfoWithParent(ReviewWithParent review) {
        return new ReviewInfoWithParent(
                convertReviewDetailsToReviewInfo(review.getReviewDetails()),
                convertParentReviewSummaryToParentReviewInfo(review.getParentReviewSummary())
        );
    }

}
