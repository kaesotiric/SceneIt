package com.example.sceneit.business.services.unit_tests;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.dto.RecommendationCandidate;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.services.discovery.DiscoveryQueueService;
import com.example.sceneit.business.services.discovery.WeightedRecommendationStrategy;
import com.example.sceneit.business.services.questionnaire.QuestionnaireNotFoundException;
import com.example.sceneit.business.services.questionnaire.UserQuestionnaireService;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ParentReviewInfo;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.services.review.dto.ReviewInfoWithParent;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.MovieRecommendationPersistence;

import org.junit.Before;
import org.junit.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DiscoveryQueueServiceTest {
    private static final long ACCOUNT_ID = 1L;
    private UserQuestionnaireService questionnaireService;
    private ReviewService reviewService;
    private MovieRecommendationPersistence persistence;
    private SessionManager sessionManager;
    private DiscoveryQueueService discoveryQueueService;
    private RecommendationCandidate interstellar;
    private RecommendationCandidate hungerGames;
    private RecommendationCandidate inception;
    private RecommendationCandidate howToLoseAGuy;

    @Before
    public void setUp(){
        questionnaireService = mock(UserQuestionnaireService.class);
        reviewService = mock(ReviewService.class);
        persistence = mock(MovieRecommendationPersistence.class);
        sessionManager = new SessionManager();
        // Creates a logged in acc
        sessionManager.startSession(new AccountInfo(ACCOUNT_ID, "PopcornGoblin", "Certified Couch Critic"));

        discoveryQueueService = new DiscoveryQueueService(
                questionnaireService, reviewService, sessionManager,
                persistence, new WeightedRecommendationStrategy());

        interstellar = createCandidate(157336L, "Interstellar", List.of(878L, 12L, 18L));
        hungerGames = createCandidate(70160L, "The Hunger Games", List.of(878L, 12L, 14L));
        inception = createCandidate(27205L, "Inception", List.of(28L, 878L, 12L));
        howToLoseAGuy = createCandidate(9919L, "How to Lose a Guy in 10 Days", List.of(35L, 10749L));

        // Default questionnaire w/o preferences
        when(questionnaireService.getQuestionnaire(ACCOUNT_ID))
                .thenReturn(new UserQuestionnaire(ACCOUNT_ID,
                        List.of(), List.of(), List.of(), List.of(), List.of()));

        // Default acc no reviews
        when(reviewService.getAllReviewsByAccountId()).thenReturn(List.of());
    }

    // Checks recommendations based only on questionnaire
    @Test
    public void generateQueue_shouldRecommendMoviesBasedOnQuestionnaire(){
        UserQuestionnaire questionnaire = new UserQuestionnaire(
                ACCOUNT_ID,
                List.of(878L),
                List.of(6193L),
                List.of(525L),
                List.of(inception.getMovieId()),
                List.of(10749L)
        );

        when(questionnaireService.getQuestionnaire(ACCOUNT_ID)).thenReturn(questionnaire);
        when(persistence.getMoviesByGenreIds(List.of(878L), 1))
                .thenReturn(List.of(inception, interstellar, hungerGames));
        when(persistence.getMoviesByActorIds(List.of(6193L), 1))
                .thenReturn(List.of(inception, howToLoseAGuy));
        when(persistence.getMoviesByDirectorId(525L))
                .thenReturn(List.of(inception, interstellar, hungerGames));
        when(persistence.getRecommendedMovies(inception.getMovieId(), 1))
                .thenReturn(List.of(interstellar, howToLoseAGuy));
        List<MoviePreview> results = discoveryQueueService.generateQueue(2);

        assertEquals(2, results.size());

        assertEquals("Interstellar", results.get(0).getTitle());
        assertEquals("The Hunger Games", results.get(1).getTitle());

        // Fav movie and disliked genre should be excluded
        assertFalse(containsMovie(results, inception.getMovieId()));
        assertFalse(containsMovie(results, howToLoseAGuy.getMovieId()));

        verify(persistence, never()).getPopularMovies(anyInt());
    }

    // Checks positive and negative influence of reviews
    @Test
    public void generateQueue_shouldAdjustRecommendationsBasedOnReviews(){

        setFavouriteGenre(878L);

        when(persistence.getMoviesByGenreIds(List.of(878L), 1))
                .thenReturn(List.of(inception));
        when(reviewService.getAllReviewsByAccountId())
                .thenReturn(List.of(
                        createReview(interstellar.getMovieId(), 5, 2),
                        createReview(howToLoseAGuy.getMovieId(), 1, 1)
                ));
        // Related movies from a highly rated movie
        when(persistence.getRecommendedMovies(interstellar.getMovieId(), 1))
                .thenReturn(List.of(hungerGames));
        // Related movies from a poorly rated movie
        when(persistence.getRecommendedMovies(howToLoseAGuy.getMovieId(), 1))
                .thenReturn(List.of(inception));

        List<MoviePreview> results = discoveryQueueService.generateQueue(2);

        assertEquals(1, results.size());

        // The Hunger Games has 4 pts
        assertEquals("The Hunger Games", results.get(0).getTitle());

        // Inception has -1 pt
        assertFalse(containsMovie(results, inception.getMovieId()));
    }

    // Checks if reviewed movies are excluded regardless of rating
    @Test
    public void generateQueue_shouldExcludeReviewedMovies(){
        setFavouriteGenre(878L);
        when(persistence.getMoviesByGenreIds(List.of(878L), 1))
                .thenReturn(List.of(inception, interstellar, hungerGames));

        when(reviewService.getAllReviewsByAccountId())
                .thenReturn(List.of(
                        createReview(inception.getMovieId(), 5, 3),
                        createReview(interstellar.getMovieId(), 1, 2),
                        createReview(howToLoseAGuy.getMovieId(), 3, 1)
                ));

        when(persistence.getRecommendedMovies(inception.getMovieId(), 1))
                .thenReturn(List.of(interstellar, hungerGames, howToLoseAGuy));

        when(persistence.getRecommendedMovies(interstellar.getMovieId(), 1))
                .thenReturn(List.of(inception));

        List<MoviePreview> results = discoveryQueueService.generateQueue(1);

        assertEquals(1, results.size());
        assertEquals("The Hunger Games", results.get(0).getTitle());

        assertFalse(containsMovie(results, inception.getMovieId()));
        assertFalse(containsMovie(results, interstellar.getMovieId()));
        assertFalse(containsMovie(results, howToLoseAGuy.getMovieId()));
    }

    // Checks if neutral reviews are excluded w/o extra tmdb requests
    @Test
    public void generateQueue_shouldSkipRelatedMoviesForNeutralReviews(){
        setFavouriteGenre(878L);
        when(persistence.getMoviesByGenreIds(List.of(878L), 1))
                .thenReturn(List.of(inception, hungerGames));

        when(reviewService.getAllReviewsByAccountId())
                .thenReturn(List.of(createReview(inception.getMovieId(), 3, 1)));

        List<MoviePreview> results = discoveryQueueService.generateQueue(1);

        assertEquals(1, results.size());
        assertEquals("The Hunger Games", results.get(0).getTitle());

        // A 3 star review should not retrieve related movies
        verify(persistence, never()).getRecommendedMovies(anyLong(), anyInt());
    }

    // Checks if older reviewed movies are still excluded
    @Test
    public void generateQueue_shouldExcludeOlderReviewedMovies(){
        setFavouriteGenre(878L);
        List<ReviewInfoWithParent> reviews = new ArrayList<>();

        // Old review outside the 10 most recent reviews
        reviews.add(createReview(inception.getMovieId(), 5, 1));

        // Creates 10 newer reviews
        for (int i = 0; i < 10; i++){
            reviews.add(createReview(1000L + i, 3, i + 2));
        }

        when(reviewService.getAllReviewsByAccountId()).thenReturn(reviews);
        when(persistence.getMoviesByGenreIds(List.of(878L), 1))
                .thenReturn(List.of(inception, hungerGames));

        List<MoviePreview> results = discoveryQueueService.generateQueue(1);

        assertEquals(1, results.size());
        assertEquals("The Hunger Games", results.get(0).getTitle());

        // Old review should not influence scores
        verify(persistence, never()).getRecommendedMovies(inception.getMovieId(), 1);
    }

    // Checks if comments are ignored when generating recommendations
    @Test
    public void generateQueue_shouldIgnoreReviewComments(){
        setFavouriteGenre(878L);
        ReviewInfo comment = new ReviewInfo(
                99L, ACCOUNT_ID, "Certified Couch Critic", null,
                Instant.now(), null, null,
                "Your movie opinions are questionable", 0, 0, null, false);

        ParentReviewInfo parent = new ParentReviewInfo(
                50L, 2L, "Movie Expert", "Best movie ever");

        when(reviewService.getAllReviewsByAccountId())
                .thenReturn(List.of(new ReviewInfoWithParent(comment, parent)));
        when(persistence.getMoviesByGenreIds(List.of(878L), 1))
                .thenReturn(List.of(inception));
        List<MoviePreview> results = discoveryQueueService.generateQueue(1);

        assertEquals(1, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        verify(persistence, never()).getRecommendedMovies(anyLong(), anyInt());
    }

    // Checks if popular movies fill remaining slots
    @Test
    public void generateQueue_shouldFillRemainingSlotsWithPopularMovies(){
        UserQuestionnaire questionnaire = new UserQuestionnaire(
                ACCOUNT_ID,
                List.of(878L),
                List.of(),
                List.of(),
                List.of(),
                List.of(10749L)
        );

        when(questionnaireService.getQuestionnaire(ACCOUNT_ID)).thenReturn(questionnaire);
        when(reviewService.getAllReviewsByAccountId())
                .thenReturn(List.of(createReview(inception.getMovieId(), 3, 1)));
        when(persistence.getMoviesByGenreIds(List.of(878L), 1))
                .thenReturn(List.of(hungerGames));
        when(persistence.getPopularMovies(1))
                .thenReturn(List.of(inception, howToLoseAGuy, hungerGames));
        when(persistence.getPopularMovies(2)).thenReturn(List.of(interstellar));

        List<MoviePreview> results = discoveryQueueService.generateQueue(2);

        assertEquals(2, results.size());
        assertEquals("The Hunger Games", results.get(0).getTitle());
        assertEquals("Interstellar", results.get(1).getTitle());

        // Fallback should still respect exclusions
        assertFalse(containsMovie(results, inception.getMovieId()));
        assertFalse(containsMovie(results, howToLoseAGuy.getMovieId()));

        verify(persistence).getPopularMovies(1);
        verify(persistence).getPopularMovies(2);
        verify(persistence, never()).getPopularMovies(3);
    }

    // Checks if related movies are retrieved only once
    @Test
    public void generateQueue_shouldReuseCachedRelatedMovies(){
        UserQuestionnaire questionnaire = new UserQuestionnaire(
                ACCOUNT_ID,
                List.of(),
                List.of(),
                List.of(),
                List.of(inception.getMovieId()),
                List.of()
        );

        when(questionnaireService.getQuestionnaire(ACCOUNT_ID)).thenReturn(questionnaire);
        when(reviewService.getAllReviewsByAccountId())
                .thenReturn(List.of(createReview(inception.getMovieId(), 5, 1)));
        when(persistence.getRecommendedMovies(inception.getMovieId(), 1))
                .thenReturn(List.of(hungerGames));
        List<MoviePreview> results = discoveryQueueService.generateQueue(1);

        assertEquals(1, results.size());
        assertEquals("The Hunger Games", results.get(0).getTitle());

        // Same movie appears in questionnaire and reviews
        verify(persistence, times(1)).getRecommendedMovies(inception.getMovieId(), 1);
    }

    // Checks if acc requires a completed questionnaire
    @Test
    public void generateQueue_shouldThrowExceptionWhenQuestionnaireIsMissing(){
        when(questionnaireService.getQuestionnaire(ACCOUNT_ID)).thenReturn(null);
        assertThrows(QuestionnaireNotFoundException.class, () -> discoveryQueueService.generateQueue(10));
        verifyNoInteractions(persistence);
    }

    // Checks if personalized recommendations require login
    @Test
    public void generateQueue_shouldThrowExceptionWhenUserIsNotLoggedIn(){
        sessionManager.endSession();
        assertThrows(AuthenticationException.class, () -> discoveryQueueService.generateQueue(10));
        verifyNoInteractions(persistence);
    }

    // Checks if invalid queue limits are rejected
    @Test
    public void generateQueue_shouldThrowExceptionWhenLimitIsInvalid(){
        assertThrows(IllegalArgumentException.class, () -> discoveryQueueService.generateQueue(0));
        verifyNoInteractions(persistence);
    }

    // Helpers

    // Creates a questionnaire w/ one fav genre
    private void setFavouriteGenre(long genreId){
        UserQuestionnaire questionnaire = new UserQuestionnaire(
                ACCOUNT_ID, List.of(genreId), List.of(),
                List.of(), List.of(), List.of());

        when(questionnaireService.getQuestionnaire(ACCOUNT_ID)).thenReturn(questionnaire);
    }

    // Creates movie candidate w/o calling tmdb
    private RecommendationCandidate createCandidate(long movieId, String title, List<Long> genreIds){
        MoviePreview movie = new MoviePreview(movieId, title, "Movie overview", null, 8.0);
        return new RecommendationCandidate(movie, genreIds);
    }

    // Creates a movie review w/ a specified rating and timestamp
    private ReviewInfoWithParent createReview(long movieId, int rating, long timestamp){
        ReviewInfo review = new ReviewInfo(
                movieId, ACCOUNT_ID, "Certified Couch Critic", movieId,
                Instant.ofEpochSecond(timestamp), null, rating,
                "Popcorn was consumed during this movie", 0, 0, null, false);

        return new ReviewInfoWithParent(review, null);
    }

    // Checks if movie exists in recommendation results
    private boolean containsMovie(List<MoviePreview> movies, long movieId){
        for (MoviePreview movie: movies){
            if (movie.getMovieId() == movieId){
                return true;
            }
        }
        return false;
    }
}