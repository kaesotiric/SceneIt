package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.ReviewValidationException;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.domain.validators.ReviewValidators;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.exceptions.AuthorizationException;
import com.example.sceneit.business.services.account.dto.AccountInfo;
import com.example.sceneit.business.services.review.InvalidReviewTimestampException;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.CreateReviewRequest;
import com.example.sceneit.business.services.review.dto.UpdateReviewRequest;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReviewServiceTest {

    private ReviewService reviewService;
    private ReviewPersistence reviewPersistence;
    private SessionManager sessionManager;
    private final Clock fixedClock = Clock.fixed(Instant.parse("2007-12-03T10:15:30.00Z"), ZoneOffset.UTC);
    private final AccountInfo accountInfo = new AccountInfo(1L, "username", "nickname");

    @Before
    public void setUp(){
        this.reviewPersistence = Mockito.mock(ReviewPersistence.class);
        this.sessionManager = new SessionManager();
        this.reviewService = new ReviewService(reviewPersistence, fixedClock, sessionManager);
        this.sessionManager.startSession(this.accountInfo);
    }

    @Test
    public void createReview_shouldSuccessAndPassCorrectValues_whenInputValid(){
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MIN + 1, "content");

        reviewService.createReview(createReviewRequest);

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewPersistence).addReview(captor.capture());
        Review passed = captor.getValue();
        assertEquals(accountInfo.getId(), passed.getAccountId());
        assertEquals(createReviewRequest.getMovieId(), passed.getMovieId());
        assertEquals(fixedClock.instant(), passed.getCreatedAt());
        assertNull(passed.getUpdatedAt());
        assertEquals(createReviewRequest.getRating(), passed.getRating());
        assertEquals(createReviewRequest.getContent(), passed.getContent());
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
    public void createReview_shouldThrowAuthenticationException_whenNoUserLoggedIn(){
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MIN + 1, "content");
        sessionManager.endSession();

        assertThrows(AuthenticationException.class,
                () -> reviewService.createReview(createReviewRequest));
    }

    @Test
    public void updateReview_shouldSuccessAndPassCorrectValues_whenInputValid(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, accountInfo.getId(), createdAt, ReviewValidators.RATING_MAX - 1, "content");

        reviewService.updateReview(updateReviewRequest);

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewPersistence).updateReview(captor.capture());
        Review passed = captor.getValue();
        assertEquals(updateReviewRequest.getReviewId(), passed.getId());
        assertEquals(updateReviewRequest.getAuthorAccountId(), passed.getAccountId());
        assertEquals(updateReviewRequest.getMovieId(), passed.getMovieId());
        assertEquals(updateReviewRequest.getCreatedAt(), passed.getCreatedAt());
        assertEquals(fixedClock.instant(), passed.getUpdatedAt());
        assertEquals(updateReviewRequest.getReviewId(), passed.getId());
        assertEquals(updateReviewRequest.getContent(), passed.getContent());
    }

    @Test
    public void updateReview_shouldThrowAuthorizationException_whenCurrentUserIsNotTheAuthor(){
        Instant createdAAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, accountInfo.getId() + 1, createdAAt, ReviewValidators.RATING_MIN + 1, "content");

        assertThrows(AuthorizationException.class,
                () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenRatingInvalid(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, accountInfo.getId(), createdAt, ReviewValidators.RATING_MAX + 1, "content");

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateReviewRequest));

        assertEquals(ReviewValidationException.Field.RATING, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenContentInvalid(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, 1L, accountInfo.getId(), createdAt, ReviewValidators.RATING_MIN + 1, "");

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateReviewRequest));

        assertEquals(ReviewValidationException.Field.CONTENT, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowInvalidReviewTimestampException_whenCreationTimeIsLaterThanNow(){
        Instant createdAt = fixedClock.instant().plusSeconds(1);
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, 1L, accountInfo.getId(), createdAt, ReviewValidators.RATING_MAX - 1, "content");

        assertThrows(InvalidReviewTimestampException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowAuthenticationException_ifUserNotLoggedIn(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, 1L, accountInfo.getId(), createdAt, ReviewValidators.RATING_MAX - 1, "content");
        sessionManager.endSession();

        assertThrows(AuthenticationException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

}
