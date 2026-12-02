package com.example.sceneit.business.services.unit_tests;

import com.example.sceneit.business.domain.ReviewValidationException;
import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.business.domain.entities.LikeType;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.domain.validators.ReviewValidators;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.exceptions.AuthorizationException;
import com.example.sceneit.business.services.review.InvalidReviewInteractionException;
import com.example.sceneit.business.services.review.InvalidReviewTimestampException;
import com.example.sceneit.business.services.review.ReviewNotFoundException;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.CreateReviewRequest;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.services.review.dto.UpdateReviewRequest;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.dto.ReviewDetails;
import com.example.sceneit.persistence.dto.ReviewLike;
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReviewServiceTest {

    private ReviewService reviewService;
    private ReviewPersistence reviewPersistence;
    private LikePersistence likePersistence;
    private SessionManager sessionManager;
    private final Clock fixedClock = Clock.fixed(Instant.parse("2007-12-03T10:15:30.00Z"), ZoneOffset.UTC);
    private final AccountInfo accountInfo = new AccountInfo(1L, "username", "nickname");

    @Before
    public void setUp()
    {
        this.reviewPersistence = mock(ReviewPersistence.class);
        this.likePersistence = mock(LikePersistence.class);
        this.sessionManager = mock(SessionManager.class);
        this.reviewService = new ReviewService(reviewPersistence, likePersistence, fixedClock, sessionManager);
    }

    @Test
    public void createReview_shouldSuccessAndPassCorrectValues_whenInputValid(){
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MIN + 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.addReview(any(Review.class))).thenReturn(1L);

        ReviewInfo reviewInfo = reviewService.createReview(createReviewRequest);

        // check for values passed to persistence
        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewPersistence).addReview(captor.capture());
        Review passed = captor.getValue();
        assertEquals(accountInfo.getId(), passed.getAccountId());
        assertEquals(Long.valueOf(createReviewRequest.getMovieId()), passed.getMovieId());
        assertEquals(fixedClock.instant(), passed.getCreatedAt());
        assertNull(passed.getUpdatedAt());
        assertEquals(Integer.valueOf(createReviewRequest.getRating()), passed.getRating());
        assertEquals(createReviewRequest.getContent(), passed.getContent());
        // check for values returned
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
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MIN + 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class,
                () -> reviewService.createReview(createReviewRequest));
    }

    @Test
    public void createReview_shouldThrowReviewValidationException_whenRatingInvalid(){
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MIN - 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.createReview(createReviewRequest));

        assertEquals(ReviewValidationException.Field.RATING, reviewValidationException.getField());
    }

    @Test
    public void createReview_shouldThrowReviewValidationException_whenContentInvalid(){
        CreateReviewRequest createReviewRequest = new CreateReviewRequest(1L, ReviewValidators.RATING_MAX - 1, null);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.createReview(createReviewRequest));

        assertEquals(ReviewValidationException.Field.CONTENT, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldSuccessAndPassCorrectValues_whenInputValid(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX - 1, "content");
        ReviewLike likes = new ReviewLike(10, 10, LikeType.LIKE);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId());
        when(reviewPersistence.getLikesByReviewID(anyLong(), anyLong())).thenReturn(likes);

        ReviewInfo reviewInfo = reviewService.updateReview(updateReviewRequest);

        // check for values passed to persistence
        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewPersistence).updateReview(captor.capture());
        Review passed = captor.getValue();
        assertEquals(updateReviewRequest.getReviewId(), passed.getId());
        assertEquals(Long.valueOf(updateReviewRequest.getMovieId()), passed.getMovieId());
        assertEquals(updateReviewRequest.getCreatedAt(), passed.getCreatedAt());
        assertEquals(fixedClock.instant(), passed.getUpdatedAt());
        assertEquals(Integer.valueOf(updateReviewRequest.getRating()), passed.getRating());
        assertEquals(updateReviewRequest.getContent(), passed.getContent());
        // check for values returned
        assertEquals(updateReviewRequest.getReviewId(), reviewInfo.getId());
        assertEquals(accountInfo.getNickname(), reviewInfo.getAuthorNickname());
        assertEquals(updateReviewRequest.getMovieId(), reviewInfo.getMovieId());
        assertEquals(updateReviewRequest.getCreatedAt(), reviewInfo.getCreatedAt());
        assertEquals(fixedClock.instant(), reviewInfo.getUpdatedAt());
        assertEquals(updateReviewRequest.getRating(), reviewInfo.getRating());
        assertEquals(updateReviewRequest.getContent(), reviewInfo.getContent());
        assertEquals(likes.getLikes(), reviewInfo.getLikes());
        assertEquals(likes.getDislikes(), reviewInfo.getDislikes());
        assertEquals(likes.getLikeType(), reviewInfo.getLikeType());
    }

    @Test
    public void updateReview_shouldSuccessAndReturnCorrectValues_whenNoLikeDataFound(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX - 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId());
        when(reviewPersistence.getLikesByReviewID(anyLong(), anyLong())).thenReturn(null);

        ReviewInfo reviewInfo = reviewService.updateReview(updateReviewRequest);

        // all other fields tested in above tests so no need to assert them again
        // check for like statistics
        assertEquals(0, reviewInfo.getLikes());
        assertEquals(0, reviewInfo.getDislikes());
        assertNull(reviewInfo.getLikeType());

    }

    @Test
    public void updateReview_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX - 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewNotFoundException_whenReviewNotFound(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX - 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(null);

        assertThrows(ReviewNotFoundException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowAuthorizationException_whenCurrentUserIsNotTheAuthor(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L,  createdAt, ReviewValidators.RATING_MIN + 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId() + 1);

        assertThrows(AuthorizationException.class,
                () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenRatingInvalid(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest =
                new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX + 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId());

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateReviewRequest));

        assertEquals(ReviewValidationException.Field.RATING, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenContentInvalid(){
        Instant createdAt = fixedClock.instant().minusSeconds(1);
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MIN + 1, "");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId());

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateReviewRequest));

        assertEquals(ReviewValidationException.Field.CONTENT, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowInvalidReviewTimestampException_whenCreationTimeIsLaterThanNow(){
        Instant createdAt = fixedClock.instant().plusSeconds(1);
        UpdateReviewRequest updateReviewRequest = new UpdateReviewRequest(1L, 1L, createdAt, ReviewValidators.RATING_MAX - 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId());

        assertThrows(InvalidReviewTimestampException.class, () -> reviewService.updateReview(updateReviewRequest));
    }

    @Test
    public void getAllReviewsByMovieId_shouldReturnCorrectValues(){
        ReviewDetails review1 = new ReviewDetails(1L, 2L, "nickname1", 3L, null, fixedClock.instant().minusSeconds(1), null, ReviewValidators.RATING_MIN + 1, "bad bad movie!", 0, 0, null);
        ReviewDetails review2 = new ReviewDetails(4L, 5L, "nickname2", 6L, null, fixedClock.instant(), fixedClock.instant().plusSeconds(100), ReviewValidators.RATING_MAX, "a really good movie!", 0, 0, null);
        when(sessionManager.getCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewsByMovieID(anyLong(), anyLong())).thenReturn(List.of(review1, review2));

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
    public void getAllReviewsByMovieId_shouldAllowUserNotLogIn(){
        when(sessionManager.getCurrentAccount()).thenReturn(null);

        reviewService.getAllReviewsByMovieId(1L);

        ArgumentCaptor<Long> accountIdCaptor = ArgumentCaptor.forClass(Long.class);
        verify(reviewPersistence).getReviewsByMovieID(anyLong(), accountIdCaptor.capture());
        assertNull(accountIdCaptor.getValue());
    }

    @Test
    public void deleteReview_shouldSuccess_whenInputValid(){
        long targetId = 1L;
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId());

        reviewService.deleteReview(targetId);

        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(reviewPersistence).deleteReview(captor.capture());
        long passedId = captor.getValue();
        assertEquals(targetId, passedId);
    }

    @Test
    public void deleteReview_shouldThrowReviewNotFoundException_whenReviewNotFound(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(null);

        assertThrows(ReviewNotFoundException.class, () -> reviewService.deleteReview(1L));
    }

    @Test
    public void deleteReview_shouldThrowAuthenticationException_whenNoUserLoggedIn(){
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> reviewService.deleteReview(1L));
    }

    @Test
    public void deleteReview_shouldThrowAuthorizationException_whenCurrentUserIsNotTheAuthor(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId() + 1);

        assertThrows(AuthorizationException.class, () -> reviewService.deleteReview(1L));
    }

    @Test
    public void likeOrDislikeReview_shouldSuccess(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        long reviewId = 1L;
        LikeType likeType = LikeType.LIKE;

        reviewService.likeOrDislikeReview(reviewId, likeType);

        ArgumentCaptor<Like> captor = ArgumentCaptor.forClass(Like.class);
        verify(likePersistence).addUpdateLike(captor.capture());
        assertEquals(reviewId, captor.getValue().getReviewId());
        assertEquals(accountInfo.getId(), captor.getValue().getAccountId());
        assertEquals(likeType, captor.getValue().getLikeType());
    }

    @Test
    public void likeOrDislikeReview_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> reviewService.likeOrDislikeReview(1L, LikeType.LIKE));
    }

    @Test
    public void likeOrDislikeReview_shouldThrowInvalidReviewInteractionException_whenLikeTypeIsNull() {
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        assertThrows(InvalidReviewInteractionException.class, () -> reviewService.likeOrDislikeReview(1L, null));
    }

    @Test
    public void deleteLikeOrDislike_shouldSuccess(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        long reviewId = 1L;

        reviewService.deleteLikeOrDislike(reviewId);

        ArgumentCaptor<Long> accountIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> reviewIdCaptor = ArgumentCaptor.forClass(Long.class);
        verify(likePersistence).deleteLike(accountIdCaptor.capture(), reviewIdCaptor.capture());
        long accountIdPassed = accountIdCaptor.getValue(), reviewIdPassed = reviewIdCaptor.getValue();
        assertEquals(accountInfo.getId(), accountIdPassed);
        assertEquals(reviewId, reviewIdPassed);
    }

    @Test
    public void deleteLikeOrDislike_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> reviewService.deleteLikeOrDislike(1L));
    }

    @Test
    public void getAllCommentsUnderReviewById_shouldRetrieveCorrectData(){
        when(sessionManager.getCurrentAccount()).thenReturn(accountInfo);
        ReviewDetails review1 = new ReviewDetails(13L, 1L, "author", 1L, 1L,
                fixedClock.instant(), fixedClock.instant(), ReviewValidators.RATING_MAX, "good movie", 10, 0, LikeType.LIKE);
        ReviewDetails review2 = new ReviewDetails(14L, 2L, "author123", 1L, 1L,
                fixedClock.instant(), null, ReviewValidators.RATING_MIN, "bad movie", 0, 10, LikeType.DISLIKE);
        ReviewDetails review3 = new ReviewDetails(15L, 3L, "author456", 1L, 1L,
                fixedClock.instant(), null, (ReviewValidators.RATING_MIN + ReviewValidators.RATING_MAX) / 2, "not bad at least", 0, 0, null);
        List<ReviewDetails> reviewDetails = List.of(review1, review2, review3);
        when(reviewPersistence.getCommentsByReviewID(anyLong(), anyLong())).thenReturn(reviewDetails);

        List<ReviewInfo> result = reviewService.getAllCommentsUnderReviewById(1L);

        assertEquals(reviewDetails.size(), result.size());
        for (int i = 0; i < reviewDetails.size(); i++) {
            assertEquals(reviewDetails.get(i).getId(), result.get(i).getId());
            assertEquals(reviewDetails.get(i).getAccountId(), result.get(i).getAccountId());
            assertEquals(reviewDetails.get(i).getMovieId(), result.get(i).getMovieId());
            assertEquals(reviewDetails.get(i).getCreatedAt(), result.get(i).getCreatedAt());
            assertEquals(reviewDetails.get(i).getUpdatedAt(), result.get(i).getUpdatedAt());
            assertEquals(reviewDetails.get(i).getRating(), result.get(i).getRating());
            assertEquals(reviewDetails.get(i).getContent(), result.get(i).getContent());
            assertEquals(reviewDetails.get(i).getLikes(), result.get(i).getLikes());
            assertEquals(reviewDetails.get(i).getDislikes(), result.get(i).getDislikes());
            assertEquals(reviewDetails.get(i).getLikeType(), result.get(i).getLikeType());
        }
    }

    @Test
    public void getAllCommentsUnderReviewById_shouldRetrieveEmptyList_whenNoDataFound(){
        when(sessionManager.getCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getCommentsByReviewID(anyLong(), anyLong())).thenReturn(List.of());

        List<ReviewInfo> result = reviewService.getAllCommentsUnderReviewById(1L);

        assertTrue(result.isEmpty());
    }

    @Test
    public void getAllCommentsUnderReviewById_shouldAllowUserNotLoggedIn(){
        when(sessionManager.getCurrentAccount()).thenReturn(null);
        when(reviewPersistence.getCommentsByReviewID(anyLong(), anyLong())).thenReturn(List.of());

        List<ReviewInfo> result = reviewService.getAllCommentsUnderReviewById(1L);

        ArgumentCaptor<Long> accountIdCaptor = ArgumentCaptor.forClass(Long.class);
        verify(reviewPersistence).getCommentsByReviewID(anyLong(), accountIdCaptor.capture());
        assertNull(accountIdCaptor.getValue());
    }

    @Test
    public void getAllReviewsByAccountId_shouldRetrieveCorrectData(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        ReviewDetails review1 = new ReviewDetails(1L, 1L, "author", 1L, null,
                fixedClock.instant(), fixedClock.instant(), ReviewValidators.RATING_MAX, "good movie", 10, 0, LikeType.LIKE);
        ReviewDetails review2 = new ReviewDetails(2L, 1L, "author", 2L, null,
                fixedClock.instant(), null, ReviewValidators.RATING_MIN, "bad movie", 0, 10, LikeType.DISLIKE);
        ReviewDetails review3 = new ReviewDetails(3L, 1L, "author", 3L, null,
                fixedClock.instant(), null, (ReviewValidators.RATING_MIN + ReviewValidators.RATING_MAX) / 2, "not bad at least", 0, 0, null);
        List<ReviewDetails> reviewDetails = List.of(review1, review2, review3);
        when(reviewPersistence.getReviewsByAccountID(anyLong())).thenReturn(reviewDetails);

        List<ReviewInfo> result = reviewService.getAllReviewsByAccountId();

        assertEquals(reviewDetails.size(), result.size());
        for (int i = 0; i < reviewDetails.size(); i++) {
            assertEquals(reviewDetails.get(i).getId(), result.get(i).getId());
            assertEquals(reviewDetails.get(i).getAccountId(), result.get(i).getAccountId());
            assertEquals(reviewDetails.get(i).getMovieId(), result.get(i).getMovieId());
            assertEquals(reviewDetails.get(i).getCreatedAt(), result.get(i).getCreatedAt());
            assertEquals(reviewDetails.get(i).getUpdatedAt(), result.get(i).getUpdatedAt());
            assertEquals(reviewDetails.get(i).getRating(), result.get(i).getRating());
            assertEquals(reviewDetails.get(i).getContent(), result.get(i).getContent());
            assertEquals(reviewDetails.get(i).getLikes(), result.get(i).getLikes());
            assertEquals(reviewDetails.get(i).getDislikes(), result.get(i).getDislikes());
            assertEquals(reviewDetails.get(i).getLikeType(), result.get(i).getLikeType());
        }
    }

    @Test
    public void getAllReviewsByAccountId_shouldRetrieveEmptyList_whenNoDataFound(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewsByAccountID(anyLong())).thenReturn(List.of());

        List<ReviewInfo> result = reviewService.getAllReviewsByAccountId();

        assertTrue(result.isEmpty());
    }

    @Test
    public void getAllReviewsByAccountId_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> reviewService.getAllReviewsByAccountId());
    }

}
