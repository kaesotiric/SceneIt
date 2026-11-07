package com.example.sceneit.business.services.review;

import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.domain.validators.ReviewValidators;
import com.example.sceneit.business.exceptions.AuthorizationException;
import com.example.sceneit.business.services.review.dto.CreateReviewRequest;
import com.example.sceneit.business.services.review.dto.UpdateReviewRequest;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * Service class that provides review-related operations, including review creation, modification, etc.
 */
public class ReviewService {

    private final ReviewPersistence reviewPersistence;
    private final Clock clock; // recommended way to construct: Clock.systemUTC();
    private final SessionManager sessionManager;

    /**
     * Constructs an ReviewService instance
     *
     * @param reviewPersistence ReviewPersistence interface dependency, must not be null.
     * @param clock A clock providing access to the current instant, date and time using a time-zone, must not be null.
     * @param sessionManager the session manager to provide info for current user, must not be null.
     *
     * @see Clock
     */
    public ReviewService(ReviewPersistence reviewPersistence, Clock clock, SessionManager sessionManager) {
        this.reviewPersistence = reviewPersistence;
        this.clock = clock;
        this.sessionManager = sessionManager;
    }

    /**
     * Allows a user to create a review for a movie.
     * @param createReviewRequest dto that carries required information from ui layer, or frontend.
     * @throws com.example.sceneit.business.exceptions.AuthenticationException if user not logged in
     * @throws com.example.sceneit.business.domain.ReviewValidationException if input invalid
     */
    // TODO: depending on whether ui needs the review added for display, we may need to modify this method and interface of persistence
    public void createReview(CreateReviewRequest createReviewRequest){

        ReviewValidators.validateRating(createReviewRequest.getRating());
        ReviewValidators.validateContent(createReviewRequest.getContent());

        Instant createdAt = clock.instant(); // get current instant
        Review review = new Review(null, sessionManager.getRequiredAccountId(),
                createReviewRequest.getMovieId(), createdAt, null, createReviewRequest.getRating(),
                createReviewRequest.getContent());
        reviewPersistence.addReview(review);
    }

    /**
     * Allows a user to modify one of their reviews.
     * @param updateReviewRequest dto that carries required information from ui layer, or frontend.
     * @throws com.example.sceneit.business.exceptions.AuthenticationException if user not logged in
     * @throws AuthorizationException if current user is not the author to the review
     * @throws com.example.sceneit.business.domain.ReviewValidationException if input invalid
     */
    // TODO: same as above, we may want to return the review so that the ui can display the modified review
    public void updateReview(UpdateReviewRequest updateReviewRequest){

        long currentAccountId = sessionManager.getRequiredAccountId();
        if(currentAccountId != updateReviewRequest.getAuthorAccountId()){
            throw new AuthorizationException("Current user does not have permission to modify this review");
        }

        ReviewValidators.validateRating(updateReviewRequest.getRating());
        ReviewValidators.validateContent(updateReviewRequest.getContent());

        Instant updatedAt = clock.instant(); // get current instant
        if(updatedAt.isBefore(updateReviewRequest.getCreatedAt())){
            throw new InvalidReviewTimestampException("Review update time cannot be before its creation time");
        }

        Review review = new Review(updateReviewRequest.getReviewId(), currentAccountId, updateReviewRequest.getMovieId(),
                updateReviewRequest.getCreatedAt(), updatedAt, updateReviewRequest.getRating(), updateReviewRequest.getContent());
        reviewPersistence.updateReview(review);
    }

    /**
     * Retrieves a list of reviews that belong to a single movie.
     * @param movieId the unique movie id representing what movie's reviews to retrieve
     * @return a list of reviews of a movie
     */
    public List<Review> getAllReviewsByMovieId(long movieId){
        return reviewPersistence.getReviewsByMovieID(movieId);
    }

}
