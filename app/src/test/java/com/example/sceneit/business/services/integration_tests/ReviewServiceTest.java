package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.sceneit.business.domain.ReviewValidationException;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.entities.Review;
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
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.reals.AccountPersistenceReal;
import com.example.sceneit.persistence.reals.LikePersistenceReal;
import com.example.sceneit.persistence.reals.ReviewPersistenceReal;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;
import com.example.sceneit.testUtils.MutableClock;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ReviewServiceTest
{
    private ReviewService reviewService;
    private SessionManager sessionManager;
    private MutableClock clock;
    private final AccountInfo accountInfo = new AccountInfo(1L, "username", "nickname");
    private AccountPersistence accountPersistence;
    private ReviewPersistence reviewPersistence;
    private LikePersistence likePersistence;

    @Before
    public void setUp()
    {
        Context context = getApplicationContext();
        reviewPersistence = new ReviewPersistenceReal(context);
        accountPersistence = new AccountPersistenceReal(context);
        likePersistence = new LikePersistenceReal(context);
        this.sessionManager = new SessionManager();
        this.clock = new MutableClock(Instant.parse("2007-12-03T10:15:30.00Z"), ZoneOffset.UTC);
        this.reviewService = new ReviewService(reviewPersistence, likePersistence, clock, sessionManager);
        sessionManager.startSession(accountInfo); //Need to log a user in for this to work
    }

    @Test
    public void createReview_shouldSuccessAndPassCorrectValues_whenInputValid(){
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MIN + 1, "content");
        ReviewInfo reviewInfo = reviewService.createReview(createReviewRequest);

        assertTrue(reviewInfo.getId() > 0);
        assertEquals(accountInfo.getId(), reviewInfo.getAccountId());
        assertEquals(accountInfo.getNickname(), reviewInfo.getAuthorNickname());
        assertEquals(Long.valueOf(createReviewRequest.getMovieId()), reviewInfo.getMovieId());
        assertEquals(clock.instant(), reviewInfo.getCreatedAt());
        assertNull(reviewInfo.getUpdatedAt());
        assertEquals(Integer.valueOf(createReviewRequest.getRating()), reviewInfo.getRating());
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
        accountPersistence.insert(new Account(null, accountInfo.getUsername(), accountInfo.getNickname(), "password"));
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MAX-1, "content"));
        Instant createdAt = clock.instant();
        clock.setInstant(clock.instant().plusSeconds(1)); // change the clock to a later time
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, ReviewValidators.RATING_MAX - 1, "content");

        ReviewInfo reviewInfo = reviewService.updateReview(updateReviewRequest);

        // check for values returned
        assertEquals(updateReviewRequest.getReviewId(), reviewInfo.getId());
        assertEquals(accountInfo.getNickname(), reviewInfo.getAuthorNickname());
        assertEquals(createdAt, reviewInfo.getCreatedAt());
        assertEquals(clock.instant(), reviewInfo.getUpdatedAt());
        assertEquals(Integer.valueOf(updateReviewRequest.getRating()), reviewInfo.getRating());
        assertEquals(updateReviewRequest.getContent(), reviewInfo.getContent());
    }

    @Test
    public void updateReview_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        sessionManager.endSession(); //Simulate the user logging out
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, ReviewValidators.RATING_MAX - 1, "content");

        assertThrows(AuthenticationException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewNotFoundException_whenReviewNotFound(){
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, ReviewValidators.RATING_MAX - 1, "content");

        assertThrows(ReviewNotFoundException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowAuthorizationException_whenCurrentUserIsNotTheAuthor(){
        //Make a review with user 1
        AccountInfo newAccount = new AccountInfo(accountInfo.getId() + 1, "eviluser", "muehehe");
        accountPersistence.insert(new Account(accountInfo.getId(), accountInfo.getUsername(), accountInfo.getNickname(), "password"));
        accountPersistence.insert(new Account(newAccount.getId(), newAccount.getUsername(), newAccount.getNickname(), "password"));
        ReviewInfo res = reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MIN+1, "content"));
        System.out.println(res);
        sessionManager.endSession();
        sessionManager.startSession(newAccount); //Start a new user, user 2

        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, ReviewValidators.RATING_MIN + 1, "content");

        //User 2 should not be able to change user 1's review!
        assertThrows(AuthorizationException.class,
                () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenRatingInvalid(){
        //Make a review with user 1
        accountPersistence.insert(new Account(accountInfo.getId(), accountInfo.getUsername(), accountInfo.getNickname(), "password"));
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MIN+1, "content"));
        clock.setInstant(clock.instant().plusSeconds(1));
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, ReviewValidators.RATING_MAX + 1, "content");

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateReviewRequest));

        assertEquals(ReviewValidationException.Field.RATING, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenContentInvalid(){
        //Make a review with user 1
        accountPersistence.insert(new Account(accountInfo.getId(), accountInfo.getUsername(), accountInfo.getNickname(), "password"));
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MIN+1, "content"));
        clock.setInstant(clock.instant().plusSeconds(1));
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, ReviewValidators.RATING_MIN + 1, "");

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateReviewRequest));

        assertEquals(ReviewValidationException.Field.CONTENT, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowInvalidReviewTimestampException_whenCreationTimeIsLaterThanNow(){
        //Make a review with user 1
        accountPersistence.insert(new Account(accountInfo.getId(), accountInfo.getUsername(), accountInfo.getNickname(), "password"));
        reviewService.createReview(new CreateReviewRequest(1L, ReviewValidators.RATING_MAX-1, "content"));
        clock.setInstant(clock.instant().minusSeconds(1));
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, ReviewValidators.RATING_MAX - 1, "content");

        assertThrows(InvalidReviewTimestampException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void getAllReviewsByMovieId_shouldReturnCorrectValues(){
        Account account1 = new Account(null, "user1", "nickname1", "password");
        Account account2 = new Account(null, "user2", "nickname2", "password");
        long accountID1 = accountPersistence.insert(account1);
        long accountID2 = accountPersistence.insert(account2);

        Review review1 = new Review(null, accountID1, null, 1L, clock.instant().minusSeconds(1), null, ReviewValidators.RATING_MIN + 1, "bad bad movie!");
        Review review2 = new Review(null, accountID2, null, 1L, clock.instant(), null, ReviewValidators.RATING_MAX, "a really good movie!");

        long reviewID1 = reviewPersistence.addReview(review1);
        long reviewID2 = reviewPersistence.addReview(review2);

        List<ReviewInfo> result = reviewService.getAllReviewsByMovieId(1L);

        ReviewInfo result1 = result.get(0);
        ReviewInfo result2 = result.get(1);
        // review 1
        assertEquals(reviewID1, result1.getId());
        assertEquals(review1.getAccountId(), result1.getAccountId());
        assertEquals(account1.getNickname(), result1.getAuthorNickname());
        assertEquals(review1.getMovieId(), result1.getMovieId());
        assertEquals(review1.getCreatedAt(), result1.getCreatedAt());
        assertEquals(review1.getUpdatedAt(), result1.getUpdatedAt());
        assertEquals(review1.getRating(), result1.getRating());
        assertEquals(review1.getContent(), result1.getContent());
        // review 2
        assertEquals(reviewID2, result2.getId());
        assertEquals(review2.getAccountId(), result2.getAccountId());
        assertEquals(account2.getNickname(), result2.getAuthorNickname());
        assertEquals(review2.getMovieId(), result2.getMovieId());
        assertEquals(review2.getCreatedAt(), result2.getCreatedAt());
        assertEquals(review2.getUpdatedAt(), result2.getUpdatedAt());
        assertEquals(review2.getRating(), result2.getRating());
        assertEquals(review2.getContent(), result2.getContent());
    }

    @Test
    public void deleteReview_validInfo_shouldPass(){
        ReviewInfo review = reviewService.createReview(new CreateReviewRequest(550L, ReviewValidators.RATING_MAX, "content"));
        long movieId = review.getMovieId();
        reviewService.deleteReview(review.getId());

        List<ReviewInfo> reviews = reviewService.getAllReviewsByMovieId(movieId);
        assertTrue(reviews.isEmpty()); //Movie should no longer have any reviews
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
