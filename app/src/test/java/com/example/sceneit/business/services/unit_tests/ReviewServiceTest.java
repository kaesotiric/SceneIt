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
import com.example.sceneit.testUtils.MutableClock;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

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
    private MutableClock clock;
    private final AccountInfo accountInfo = new AccountInfo(1L, "username", "nickname");

    @Before
    public void setUp()
    {
        this.reviewPersistence = mock(ReviewPersistence.class);
        this.likePersistence = mock(LikePersistence.class);
        this.sessionManager = mock(SessionManager.class);
        this.clock = new MutableClock(Instant.parse("2007-12-03T10:15:30.00Z"), ZoneOffset.UTC);
        this.reviewService = new ReviewService(reviewPersistence, likePersistence, clock, sessionManager);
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
        assertEquals(clock.instant(), passed.getCreatedAt());
        assertNull(passed.getUpdatedAt());
        assertEquals(Integer.valueOf(createReviewRequest.getRating()), passed.getRating());
        assertEquals(createReviewRequest.getContent(), passed.getContent());
        // check for values returned
        assertTrue(reviewInfo.getId() > 0);
        assertEquals(accountInfo.getId(), reviewInfo.getAccountId());
        assertEquals(accountInfo.getNickname(), reviewInfo.getAuthorNickname());
        assertEquals(Long.valueOf(createReviewRequest.getMovieId()), reviewInfo.getMovieId());
        assertEquals(clock.instant(), reviewInfo.getCreatedAt());
        assertNull(reviewInfo.getUpdatedAt());
        assertEquals(Integer.valueOf(createReviewRequest.getRating()), reviewInfo.getRating());
        assertEquals(createReviewRequest.getContent(), reviewInfo.getContent());
        assertEquals(0, reviewInfo.getLikes());
        assertEquals(0, reviewInfo.getDislikes());
        assertNull(reviewInfo.getLikeType());
        assertFalse(reviewInfo.hasComments());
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
    public void createComment_shouldSuccessAndPassCorrectValues_whenInputValid(){
        CreateCommentRequest createCommentRequest = new CreateCommentRequest(1L, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.addReview(any(Review.class))).thenReturn(1L);

        ReviewInfo reviewInfo = reviewService.createComment(createCommentRequest);

        // check for values passed to persistence
        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewPersistence).addReview(captor.capture());
        Review passed = captor.getValue();
        assertEquals(accountInfo.getId(), passed.getAccountId());
        assertEquals(Long.valueOf(createCommentRequest.getReviewId()), passed.getParentReviewId());
        assertEquals(clock.instant(), passed.getCreatedAt());
        assertNull(passed.getUpdatedAt());
        assertEquals(createCommentRequest.getContent(), passed.getContent());
        // check for values returned
        assertTrue(reviewInfo.getId() > 0);
        assertEquals(accountInfo.getId(), reviewInfo.getAccountId());
        assertEquals(accountInfo.getNickname(), reviewInfo.getAuthorNickname());
        assertEquals(clock.instant(), reviewInfo.getCreatedAt());
        assertNull(reviewInfo.getUpdatedAt());
        assertEquals(createCommentRequest.getContent(), reviewInfo.getContent());
        assertEquals(0, reviewInfo.getLikes());
        assertEquals(0, reviewInfo.getDislikes());
        assertNull(reviewInfo.getLikeType());
        assertFalse(reviewInfo.hasComments());
    }

    @Test
    public void createComment_shouldThrowAuthenticationException_whenNoUserLoggedIn(){
        CreateCommentRequest createCommentRequest = new CreateCommentRequest(1L, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class,
                () -> reviewService.createComment(createCommentRequest));
    }

    @Test
    public void createComment_shouldThrowReviewValidationException_whenContentInvalid(){
        CreateCommentRequest createCommentRequest = new CreateCommentRequest(1L, null);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.createComment(createCommentRequest));

        assertEquals(ReviewValidationException.Field.CONTENT, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldSuccessAndPassCorrectValues_whenInputValid(){
        Instant createdAt = clock.instant().minusSeconds(1);
        UpdateRequest updateRequest =
                new UpdateRequest(1L, ReviewValidators.RATING_MAX - 1, "content");
        ReviewDetails updated = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId(), accountInfo.getNickname(), 1L,
                createdAt, clock.instant(),
                updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId());
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(updated);

        ReviewInfo reviewInfo = reviewService.updateReview(updateRequest);

        // check for values passed to persistence
        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewPersistence).updateReview(captor.capture());
        Review passed = captor.getValue();
        assertEquals(updateRequest.getReviewId(), passed.getId());
        assertEquals(clock.instant(), passed.getUpdatedAt());
        assertEquals(Integer.valueOf(updateRequest.getRating()), passed.getRating());
        assertEquals(updateRequest.getContent(), passed.getContent());
        // check for values returned
        assertEquals(updateRequest.getReviewId(), reviewInfo.getId());
        assertEquals(accountInfo.getNickname(), reviewInfo.getAuthorNickname());
        assertEquals(Long.valueOf(updated.getMovieId()), reviewInfo.getMovieId());
        assertEquals(createdAt, reviewInfo.getCreatedAt());
        assertEquals(clock.instant(), reviewInfo.getUpdatedAt());
        assertEquals(Integer.valueOf(updateRequest.getRating()), reviewInfo.getRating());
        assertEquals(updateRequest.getContent(), reviewInfo.getContent());
        assertEquals(updated.getLikes(), reviewInfo.getLikes());
        assertEquals(updated.getDislikes(), reviewInfo.getDislikes());
        assertEquals(updated.getLikeType(), reviewInfo.getLikeType());
        assertEquals(updated.hasComments(), reviewInfo.hasComments());
    }

    @Test
    public void updateReview_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        UpdateRequest updateRequest = new UpdateRequest(1L, ReviewValidators.RATING_MAX - 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> reviewService.updateReview(updateRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewNotFoundException_whenReviewNotFound_beforeUpdate(){
        UpdateRequest updateRequest =
                new UpdateRequest(1L, ReviewValidators.RATING_MAX - 1, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(null);

        assertThrows(ReviewNotFoundException.class, () -> reviewService.updateReview(updateRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewNotFoundException_whenReviewNotFound_afterUpdate(){
        UpdateRequest updateRequest =
                new UpdateRequest(1L, ReviewValidators.RATING_MIN, "bad movie");
        ReviewDetails result = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId(), accountInfo.getNickname(), 1L,
                clock.instant().minusSeconds(1), clock.instant(), updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(1L);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(result).thenReturn(null);

        assertThrows(ReviewNotFoundException.class, () -> reviewService.updateReview(updateRequest));
    }

    @Test
    public void updateReview_shouldThrowAuthorizationException_whenCurrentUserIsNotTheAuthor(){
        UpdateRequest updateRequest =
                new UpdateRequest(1L, ReviewValidators.RATING_MIN + 1, "content");
        ReviewDetails result = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId() + 1, accountInfo.getNickname(), 1L,
                clock.instant(), clock.instant(), updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(result);

        assertThrows(AuthorizationException.class,
                () -> reviewService.updateReview(updateRequest));
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenRatingInvalid(){
        UpdateRequest updateRequest =
                new UpdateRequest(1L, ReviewValidators.RATING_MAX + 1, "content");
        ReviewDetails result = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId(), accountInfo.getNickname(), 1L,
                clock.instant(), clock.instant(), updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(result);

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateRequest));

        assertEquals(ReviewValidationException.Field.RATING, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowReviewValidationException_whenContentInvalid(){
        UpdateRequest updateRequest = new UpdateRequest(1L, ReviewValidators.RATING_MIN + 1, "");
        ReviewDetails result = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId(), accountInfo.getNickname(), 1L,
                clock.instant(), clock.instant(), updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(result);

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateReview(updateRequest));

        assertEquals(ReviewValidationException.Field.CONTENT, reviewValidationException.getField());
    }

    @Test
    public void updateReview_shouldThrowInvalidReviewTimestampException_whenCreationTimeIsLaterThanNow(){
        UpdateRequest updateRequest = new UpdateRequest(1L, ReviewValidators.RATING_MAX - 1, "content");
        ReviewDetails result = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId(), accountInfo.getNickname(), 1L,
                clock.instant().plusSeconds(1), clock.instant(), updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(result);

        assertThrows(InvalidReviewTimestampException.class, () -> reviewService.updateReview(updateRequest));
    }

    @Test
    public void updateComment_shouldSuccessAndPassCorrectValues_whenInputValid(){
        Instant createdAt = clock.instant().minusSeconds(1);
        UpdateRequest updateRequest =
                new UpdateRequest(1L, 0, "content");
        ReviewDetails updated = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId(), accountInfo.getNickname(), null,
                createdAt, clock.instant(),
                updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(accountInfo.getId());
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(updated);

        ReviewInfo reviewInfo = reviewService.updateComment(updateRequest);

        // check for values passed to persistence
        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewPersistence).updateReview(captor.capture());
        Review passed = captor.getValue();
        assertEquals(updateRequest.getReviewId(), passed.getId());
        assertEquals(clock.instant(), passed.getUpdatedAt());
        assertEquals(updateRequest.getContent(), passed.getContent());
        // check for values returned
        assertEquals(updateRequest.getReviewId(), reviewInfo.getId());
        assertEquals(accountInfo.getNickname(), reviewInfo.getAuthorNickname());
        assertEquals(createdAt, reviewInfo.getCreatedAt());
        assertEquals(clock.instant(), reviewInfo.getUpdatedAt());
        assertEquals(Integer.valueOf(updateRequest.getRating()), reviewInfo.getRating());
        assertEquals(updateRequest.getContent(), reviewInfo.getContent());
        assertEquals(updated.getLikes(), reviewInfo.getLikes());
        assertEquals(updated.getDislikes(), reviewInfo.getDislikes());
        assertEquals(updated.getLikeType(), reviewInfo.getLikeType());
        assertEquals(updated.hasComments(), reviewInfo.hasComments());
    }

    @Test
    public void updateComment_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        UpdateRequest updateRequest = new UpdateRequest(1L, 0, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> reviewService.updateComment(updateRequest));
    }

    @Test
    public void updateComment_shouldThrowReviewNotFoundException_whenCommentNotFound_beforeUpdate(){
        UpdateRequest updateRequest =
                new UpdateRequest(1L, 0, "content");
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(null);

        assertThrows(ReviewNotFoundException.class, () -> reviewService.updateComment(updateRequest));
    }

    @Test
    public void updateComment_shouldThrowReviewNotFoundException_whenCommentNotFound_afterUpdate(){
        UpdateRequest updateRequest =
                new UpdateRequest(1L, 0, "bad movie");
        ReviewDetails result = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId(), accountInfo.getNickname(), 1L,
                clock.instant().minusSeconds(1), clock.instant(), updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getAuthorIdByReviewId(anyLong())).thenReturn(1L);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(result).thenReturn(null);

        assertThrows(ReviewNotFoundException.class, () -> reviewService.updateComment(updateRequest));
    }

    @Test
    public void updateComment_shouldThrowAuthorizationException_whenCurrentUserIsNotTheAuthor(){
        UpdateRequest updateRequest =
                new UpdateRequest(1L, 0, "content");
        ReviewDetails result = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId() + 1, accountInfo.getNickname(), 1L,
                clock.instant(), clock.instant(), updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(result);

        assertThrows(AuthorizationException.class,
                () -> reviewService.updateComment(updateRequest));
    }

    @Test
    public void updateComment_shouldThrowReviewValidationException_whenContentInvalid(){
        UpdateRequest updateRequest = new UpdateRequest(1L, 0, "");
        ReviewDetails result = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId(), accountInfo.getNickname(), 1L,
                clock.instant(), clock.instant(), updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(result);

        ReviewValidationException reviewValidationException = assertThrows(ReviewValidationException.class,
                () -> reviewService.updateComment(updateRequest));

        assertEquals(ReviewValidationException.Field.CONTENT, reviewValidationException.getField());
    }

    @Test
    public void updateComment_shouldThrowInvalidReviewTimestampException_whenCreationTimeIsLaterThanNow(){
        UpdateRequest updateRequest = new UpdateRequest(1L, 0, "content");
        ReviewDetails result = new ReviewDetails(updateRequest.getReviewId(),
                accountInfo.getId(), accountInfo.getNickname(), 1L,
                clock.instant().plusSeconds(1), clock.instant(), updateRequest.getRating(), updateRequest.getContent(),
                10, 5, null, true);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(result);

        assertThrows(InvalidReviewTimestampException.class, () -> reviewService.updateComment(updateRequest));
    }

    @Test
    public void getAllReviewsByMovieId_shouldReturnCorrectValues(){
        ReviewDetails review1 = new ReviewDetails(1L, 2L, "nickname1",
                3L, clock.instant().minusSeconds(1), null,
                ReviewValidators.RATING_MIN + 1, "bad bad movie!",
                0, 0, null, false);
        ReviewDetails review2 = new ReviewDetails(4L, 5L, "nickname2",
                6L,  clock.instant(), clock.instant().plusSeconds(100),
                ReviewValidators.RATING_MAX, "a really good movie!",
                0, 0, null, true);
        List<ReviewDetails> reviews = List.of(review1, review2);
        when(sessionManager.getCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewsByMovieID(anyLong(), anyLong())).thenReturn(List.of(review1, review2));

        List<ReviewInfo> result = reviewService.getAllReviewsByMovieId(1L); // any movie id would work

        assertEquals(reviews.size(), result.size());
        for (int i = 0; i < result.size(); i++) {
            ReviewDetails orig = reviews.get(i);
            ReviewInfo res = result.get(i);
            assertEquals(orig.getId(), res.getId());
            assertEquals(orig.getAccountId(), res.getAccountId());
            assertEquals(orig.getAuthorNickname(), res.getAuthorNickname());
            assertEquals(Long.valueOf(orig.getMovieId()), res.getMovieId());
            assertEquals(orig.getCreatedAt(), res.getCreatedAt());
            assertEquals(orig.getUpdatedAt(), res.getUpdatedAt());
            assertEquals(Integer.valueOf(orig.getRating()), res.getRating());
            assertEquals(orig.getContent(), res.getContent());
            assertEquals(orig.getLikes(), res.getLikes());
            assertEquals(orig.getDislikes(), res.getDislikes());
            assertEquals(orig.getLikeType(), res.getLikeType());
            assertEquals(orig.hasComments(), res.hasComments());
        }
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
    public void likeOrDislikeReview_shouldSuccessAndReturnCorrectData(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        ReviewDetails updated = new ReviewDetails(1L, 2L, "nickname",
                3L, clock.instant().minusSeconds(1), null,
                ReviewValidators.RATING_MIN + 1, "6767676767",
                67, 76, null, false);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(updated);
        long reviewId = 1L;
        LikeType likeType = LikeType.LIKE;

        ReviewInfo result = reviewService.likeOrDislikeReview(reviewId, likeType);

        // verify if the arguments it passed to persistence layer is correct
        ArgumentCaptor<Like> captor = ArgumentCaptor.forClass(Like.class);
        verify(likePersistence).addUpdateLike(captor.capture());
        assertEquals(reviewId, captor.getValue().getReviewId());
        assertEquals(accountInfo.getId(), captor.getValue().getAccountId());
        assertEquals(likeType, captor.getValue().getLikeType());
        // verify returned data
        assertEquals(updated.getId(), result.getId());
        assertEquals(updated.getAccountId(), result.getAccountId());
        assertEquals(updated.getAuthorNickname(), result.getAuthorNickname());
        assertEquals(Long.valueOf(updated.getMovieId()), result.getMovieId());
        assertEquals(updated.getCreatedAt(), result.getCreatedAt());
        assertEquals(updated.getUpdatedAt(), result.getUpdatedAt());
        assertEquals(Integer.valueOf(updated.getRating()), result.getRating());
        assertEquals(updated.getContent(), result.getContent());
        assertEquals(updated.getLikes(), result.getLikes());
        assertEquals(updated.getDislikes(), result.getDislikes());
        assertEquals(updated.getLikeType(), result.getLikeType());
        assertEquals(updated.hasComments(), result.hasComments());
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

    @Test public void likeOrDislikeReview_shouldThrowReviewNotFoundException_whenReviewNotFoundAfterUpdate(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(null);

        assertThrows(ReviewNotFoundException.class, () -> reviewService.likeOrDislikeReview(1L, LikeType.LIKE));
    }

    @Test
    public void deleteLikeOrDislike_shouldSuccessAndReturnCorrectData(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        long reviewId = 1L;
        ReviewDetails updated = new ReviewDetails(1L, 2L, "nickname",
                3L, clock.instant().minusSeconds(1), null,
                ReviewValidators.RATING_MIN + 1, "6767676767",
                67, 76, null, false);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(updated);

        ReviewInfo result = reviewService.deleteLikeOrDislike(reviewId);

        // verify of arguments passed to persistence is correct
        ArgumentCaptor<Long> accountIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> reviewIdCaptor = ArgumentCaptor.forClass(Long.class);
        verify(likePersistence).deleteLike(accountIdCaptor.capture(), reviewIdCaptor.capture());
        long accountIdPassed = accountIdCaptor.getValue(), reviewIdPassed = reviewIdCaptor.getValue();
        assertEquals(accountInfo.getId(), accountIdPassed);
        assertEquals(reviewId, reviewIdPassed);
        // verify returned data
        assertEquals(updated.getId(), result.getId());
        assertEquals(updated.getAccountId(), result.getAccountId());
        assertEquals(updated.getAuthorNickname(), result.getAuthorNickname());
        assertEquals(Long.valueOf(updated.getMovieId()), result.getMovieId());
        assertEquals(updated.getCreatedAt(), result.getCreatedAt());
        assertEquals(updated.getUpdatedAt(), result.getUpdatedAt());
        assertEquals(Integer.valueOf(updated.getRating()), result.getRating());
        assertEquals(updated.getContent(), result.getContent());
        assertEquals(updated.getLikes(), result.getLikes());
        assertEquals(updated.getDislikes(), result.getDislikes());
        assertEquals(updated.getLikeType(), result.getLikeType());
        assertEquals(updated.hasComments(), result.hasComments());
    }

    @Test
    public void deleteLikeOrDislike_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> reviewService.deleteLikeOrDislike(1L));
    }

    @Test
    public void deleteLikeOrDislike_shouldThrowReviewNotFoundException_whenReviewNotFoundAfterUpdate(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewByID(anyLong(), anyLong())).thenReturn(null);

        assertThrows(ReviewNotFoundException.class, () -> reviewService.deleteLikeOrDislike(1L));
    }

    @Test
    public void getAllCommentsUnderReviewById_shouldRetrieveCorrectData(){
        when(sessionManager.getCurrentAccount()).thenReturn(accountInfo);
        ReviewDetails review1 = new ReviewDetails(13L, 1L, "author", 1L,
                clock.instant(), clock.instant(), ReviewValidators.RATING_MAX, "good movie",
                10, 0, LikeType.LIKE, false);
        ReviewDetails review2 = new ReviewDetails(14L, 2L, "author123", 1L,
                clock.instant(), null, ReviewValidators.RATING_MIN, "bad movie",
                0, 10, LikeType.DISLIKE, true);
        ReviewDetails review3 = new ReviewDetails(15L, 3L, "author456", 1L,
                clock.instant(), null,
                (ReviewValidators.RATING_MIN + ReviewValidators.RATING_MAX) / 2, "not bad at least",
                0, 0, null, false);
        List<ReviewDetails> reviewDetails = List.of(review1, review2, review3);
        when(reviewPersistence.getCommentsByReviewID(anyLong(), anyLong())).thenReturn(reviewDetails);

        List<ReviewInfo> result = reviewService.getAllCommentsUnderReviewById(1L);

        assertEquals(reviewDetails.size(), result.size());
        for (int i = 0; i < reviewDetails.size(); i++) {
            ReviewDetails orig = reviewDetails.get(i);
            ReviewInfo res = result.get(i);
            assertEquals(orig.getId(), res.getId());
            assertEquals(orig.getAccountId(), res.getAccountId());
            assertEquals(Long.valueOf(orig.getMovieId()), res.getMovieId());
            assertEquals(orig.getCreatedAt(), res.getCreatedAt());
            assertEquals(orig.getUpdatedAt(), res.getUpdatedAt());
            assertEquals(Integer.valueOf(orig.getRating()), res.getRating());
            assertEquals(orig.getContent(), res.getContent());
            assertEquals(orig.getLikes(), res.getLikes());
            assertEquals(orig.getDislikes(), res.getDislikes());
            assertEquals(orig.getLikeType(), res.getLikeType());
            assertEquals(orig.hasComments(), res.hasComments());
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

        reviewService.getAllCommentsUnderReviewById(1L);

        ArgumentCaptor<Long> accountIdCaptor = ArgumentCaptor.forClass(Long.class);
        verify(reviewPersistence).getCommentsByReviewID(anyLong(), accountIdCaptor.capture());
        assertNull(accountIdCaptor.getValue());
    }

    @Test
    public void getAllReviewsByAccountId_shouldRetrieveCorrectData(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        ReviewDetails review1 = new ReviewDetails(4L, 1L, "author", 1L,
                clock.instant(), clock.instant(), ReviewValidators.RATING_MAX, "good movie",
                10, 0, LikeType.LIKE, false);
        ReviewDetails review2 = new ReviewDetails(5L, 1L, "author", 2L,
                clock.instant(), null, ReviewValidators.RATING_MIN, "bad movie",
                0, 10, LikeType.DISLIKE, true);
        ReviewDetails review3 = new ReviewDetails(6L, 1L, "author", 3L,
                clock.instant(), null, (ReviewValidators.RATING_MIN + ReviewValidators.RATING_MAX) / 2, "not bad at least",
                0, 0, null, false);
        ParentReviewSummary parentReview1 = new ParentReviewSummary(1L, 67L, "parent", "good movie");
        ParentReviewSummary parentReview2 = new ParentReviewSummary(2L, 67L, "parent", "medium movie");
        ParentReviewSummary parentReview3 = new ParentReviewSummary(3L, 67L, "parent", "bad movie");
        ReviewWithParent reviewWithParent1 = new ReviewWithParent(review1, parentReview1);
        ReviewWithParent reviewWithParent2 = new ReviewWithParent(review2, parentReview2);
        ReviewWithParent reviewWithParent3 = new ReviewWithParent(review3, parentReview3);
        List<ReviewWithParent> reviewWithParents = List.of(reviewWithParent1, reviewWithParent2, reviewWithParent3);
        when(reviewPersistence.getReviewsByAccountID(anyLong())).thenReturn(reviewWithParents);

        List<ReviewInfoWithParent> result = reviewService.getAllReviewsByAccountId();

        assertEquals(reviewWithParents.size(), result.size());
        for (int i = 0; i < reviewWithParents.size(); i++) {
            ReviewWithParent reviewWithParent = reviewWithParents.get(i);
            ReviewInfoWithParent reviewInfoWithParent = result.get(i);
            ReviewDetails origReview = reviewWithParent.getReviewDetails();
            ReviewInfo resReview = reviewInfoWithParent.getReviewInfo();
            ParentReviewSummary origParent = reviewWithParent.getParentReviewSummary();
            ParentReviewInfo resParent = reviewInfoWithParent.getParentReviewInfo();
            assertEquals(origReview.getId(), resReview.getId());
            assertEquals(origReview.getAccountId(), resReview.getAccountId());
            assertEquals(origReview.getAuthorNickname(), resReview.getAuthorNickname());
            assertEquals(Long.valueOf(origReview.getMovieId()), resReview.getMovieId());
            assertEquals(origReview.getCreatedAt(), resReview.getCreatedAt());
            assertEquals(origReview.getUpdatedAt(), resReview.getUpdatedAt());
            assertEquals(Integer.valueOf(origReview.getRating()), resReview.getRating());
            assertEquals(origReview.getCreatedAt(), resReview.getCreatedAt());
            assertEquals(origReview.getLikes(), resReview.getLikes());
            assertEquals(origReview.getDislikes(), resReview.getDislikes());
            assertEquals(origReview.getLikeType(), resReview.getLikeType());
            assertEquals(origReview.hasComments(), resReview.hasComments());
            assertEquals(origParent.getReviewId(), resParent.getReviewId());
            assertEquals(origParent.getAuthorId(), resParent.getAuthorId());
            assertEquals(origParent.getAuthorNickname(), resParent.getAuthorName());
            assertEquals(origParent.getContent(), resParent.getContent());
        }
    }

    @Test
    public void getAllReviewsByAccountId_shouldReturnNullParent_whenPostIsAReview(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        ReviewDetails review = new ReviewDetails(4L, 1L, "author", 2L,
                clock.instant(), null, ReviewValidators.RATING_MAX, "great movie",
                0, 0, null, false);
        when(reviewPersistence.getReviewsByAccountID(anyLong()))
                .thenReturn(List.of(new ReviewWithParent(review, null)));

        List<ReviewInfoWithParent> result = reviewService.getAllReviewsByAccountId();

        // a normal review has no parent, so the screen can tell it apart from a reply
        assertNull(result.get(0).getParentReviewInfo());
    }

    @Test
    public void getAllReviewsByAccountId_shouldRetrieveEmptyList_whenNoDataFound(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(reviewPersistence.getReviewsByAccountID(anyLong())).thenReturn(List.of());

        List<ReviewInfoWithParent> result = reviewService.getAllReviewsByAccountId();

        assertTrue(result.isEmpty());
    }

    @Test
    public void getAllReviewsByAccountId_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> reviewService.getAllReviewsByAccountId());
    }

    @Test
    public void getAllReviewsByAccountIdMostLiked_shouldPutMostLikedFirst(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        ReviewDetails fewLikes = new ReviewDetails(4L, 1L, "author", 2L,
                clock.instant(), null, ReviewValidators.RATING_MAX, "newer post",
                1, 0, null, false);
        ReviewDetails manyLikes = new ReviewDetails(5L, 1L, "author", 3L,
                clock.instant(), null, ReviewValidators.RATING_MAX, "older post",
                10, 0, null, false);
        // persistence gives newest first, so the less liked post comes first here
        when(reviewPersistence.getReviewsByAccountID(anyLong())).thenReturn(List.of(
                new ReviewWithParent(fewLikes, null), new ReviewWithParent(manyLikes, null)));

        List<ReviewInfoWithParent> result = reviewService.getAllReviewsByAccountIdMostLiked();

        assertEquals(5L, result.get(0).getReviewInfo().getId());
        assertEquals(4L, result.get(1).getReviewInfo().getId());
    }
}
