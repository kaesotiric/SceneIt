package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.sceneit.business.domain.ReviewValidationException;
import com.example.sceneit.business.domain.validators.ReviewValidators;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.exceptions.AuthorizationException;
import com.example.sceneit.business.services.review.InvalidReviewTimestampException;
import com.example.sceneit.business.services.review.ReviewNotFoundException;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.CreateReviewRequest;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.services.review.dto.UpdateReviewRequest;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.ReviewPersistenceReal;
import com.example.sceneit.persistence.dto.ReviewWithAuthor;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ReviewServiceTest
{
    private ReviewService reviewService;
    private SessionManager sessionManager;
    private final Clock fixedClock = Clock.fixed(Instant.parse("2007-12-03T10:15:30.00Z"), ZoneOffset.UTC);
    private final AccountInfo accountInfo = new AccountInfo(1L, "username", "nickname");

    @Before
    public void setUp()
    {
        Context context = getApplicationContext();
        ReviewPersistence reviewPersistence = new ReviewPersistenceReal(context);
        this.sessionManager = new SessionManager();
        this.reviewService = new ReviewService(reviewPersistence, fixedClock, sessionManager);
        sessionManager.startSession(accountInfo); //Need to log a user in for this to work
    }

    @Test
    public void createReview_shouldSuccessAndPassCorrectValues_whenInputValid(){
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MIN + 1, "content");
        ReviewInfo reviewInfo = reviewService.createReview(createReviewRequest);

        assertTrue(reviewInfo.getId() > 0);
        assertEquals(accountInfo.getId(), reviewInfo.getAccountId());
        assertEquals(accountInfo.getNickname(), reviewInfo.getAuthorNickname());
        assertEquals(createReviewRequest.getMovieId(), reviewInfo.getMovieId());
        assertEquals(fixedClock.instant(), reviewInfo.getCreatedAt());
        assertNull(reviewInfo.getUpdatedAt());
        assertEquals(createReviewRequest.getRating(), reviewInfo.getRating());
        assertEquals(createReviewRequest.getContent(), reviewInfo.getContent());
    }

    @Test
    public void createReview_shouldThrowAuthenticationException_whenNoUserLoggedIn(){
        sessionManager.endSession(); //Simulate the user logging out
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MIN + 1, "content");

        assertThrows(AuthenticationException.class,
                () -> reviewService.createReview(createReviewRequest));
    }

    @Test
    public void createReview_shouldThrowReviewValidationException_whenRatingInvalid(){
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MIN - 1, "content");

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.createReview(createReviewRequest));

        assertEquals(ReviewValidationException.Field.RATING, reviewValidationException.getField());
    }

    @Test
    public void createReview_shouldThrowReviewValidationException_whenContentInvalid(){
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MAX - 1, null);

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.createReview(createReviewRequest));

        assertEquals(ReviewValidationException.Field.CONTENT, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldSuccessAndPassCorrectValues_whenInputValid(){
        //Make a review with user 1
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MAX-1, "content"));
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX - 1, "content");

        ReviewInfo reviewInfo = reviewService.updateReview(updateReviewRequest);

        // check for values returned
        assertEquals(updateReviewRequest.getReviewId(), reviewInfo.getId());
        assertEquals(accountInfo.getNickname(), reviewInfo.getAuthorNickname());
        assertEquals(updateReviewRequest.getMovieId(), reviewInfo.getMovieId());
        assertEquals(updateReviewRequest.getCreatedAt(), reviewInfo.getCreatedAt());
        assertEquals(fixedClock.instant(), reviewInfo.getUpdatedAt());
        assertEquals(updateReviewRequest.getRating(), reviewInfo.getRating());
        assertEquals(updateReviewRequest.getContent(), reviewInfo.getContent());
    }

    @Test
    public void updateReview_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        sessionManager.endSession(); //Simulate the user logging out
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX - 1, "content");

        assertThrows(AuthenticationException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewNotFoundException_whenReviewNotFound(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX - 1, "content");

        assertThrows(ReviewNotFoundException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowAuthorizationException_whenCurrentUserIsNotTheAuthor(){
        //Make a review with user 1
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MIN+1, "content"));
        sessionManager.endSession();
        sessionManager.startSession(new AccountInfo(2L, "eviluser", "muehehe")); //Start a new user, user 2

        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L,  createdAt, ReviewValidators.RATING_MIN + 1, "content");

        //User 2 should not be able to change user 1's review!
        assertThrows(AuthorizationException.class,
                () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenRatingInvalid(){
        //Make a review with user 1
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MIN+1, "content"));
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX + 1, "content");

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateReviewRequest));

        assertEquals(ReviewValidationException.Field.RATING, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenContentInvalid(){
        //Make a review with user 1
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MIN+1, "content"));
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MIN + 1, "");

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateReviewRequest));

        assertEquals(ReviewValidationException.Field.CONTENT, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowInvalidReviewTimestampException_whenCreationTimeIsLaterThanNow(){
        //Make a review with user 1
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MAX-1, "content"));
        Instant createdAt = fixedClock.instant().plusSeconds(1);
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX - 1, "content");

        assertThrows(InvalidReviewTimestampException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void getAllReviewsByMovieId_shouldReturnCorrectValues(){
        ReviewWithAuthor review1 = new ReviewWithAuthor(1L, 2L, "nickname1", 3L, fixedClock.instant().minusSeconds(1), null, ReviewValidators.RATING_MIN + 1, "bad bad movie!");
        ReviewWithAuthor review2 = new ReviewWithAuthor(4L, 5L, "nickname2", 6L, fixedClock.instant(), fixedClock.instant().plusSeconds(100), ReviewValidators.RATING_MAX, "a really good movie!");

        List<ReviewInfo> result = reviewService.getAllReviewsByMovieId(1L); // any movie id would work

        ReviewInfo result1 = result.get(0);
        ReviewInfo result2 = result.get(1);
        // review 1
        assertEquals(review1.getId(), result1.getId());
        assertEquals(review1.getAccountId(), result1.getAccountId());
        assertEquals(review1.getAuthorNickname(), result1.getAuthorNickname());
        assertEquals(review1.getMovieId(), result1.getMovieId());
        assertEquals(review1.getCreatedAt(), result1.getCreatedAt());
        assertEquals(review1.getUpdatedAt(), result1.getUpdatedAt());
        assertEquals(review1.getRating(), result1.getRating());
        assertEquals(review1.getContent(), result1.getContent());
        // review 2
        assertEquals(review2.getId(), result2.getId());
        assertEquals(review2.getAccountId(), result2.getAccountId());
        assertEquals(review2.getAuthorNickname(), result2.getAuthorNickname());
        assertEquals(review2.getMovieId(), result2.getMovieId());
        assertEquals(review2.getCreatedAt(), result2.getCreatedAt());
        assertEquals(review2.getUpdatedAt(), result2.getUpdatedAt());
        assertEquals(review2.getRating(), result2.getRating());
        assertEquals(review2.getContent(), result2.getContent());
    }

    @Test
    public void deleteReview_shouldThrowReviewNotFoundException_whenReviewNotFound(){
        assertThrows(ReviewNotFoundException.class, () -> reviewService.deleteReview(1L));
    }

    @Test
    public void deleteReview_shouldThrowAuthenticationException_whenNoUserLoggedIn(){
        //Make a review with user 1
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MIN+1, "content"));
        sessionManager.endSession(); //Log the user out
        assertThrows(AuthenticationException.class, () -> reviewService.deleteReview(1L));
    }

    @Test
    public void deleteReview_shouldThrowAuthorizationException_whenCurrentUserIsNotTheAuthor(){
        //Make a review with user 1
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MIN+1, "content"));
        sessionManager.endSession(); //Log the user out
        sessionManager.startSession(new AccountInfo(2L, "eviluser", "muehehe")); //Start a new user

        //User 2 should not be able to delete someone elses review
        assertThrows(AuthorizationException.class, () -> reviewService.deleteReview(1L));
    }

}
