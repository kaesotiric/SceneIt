package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.junit.Assert.*;

import android.content.Context;
import android.content.ContextWrapper;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.exceptions.AuthenticationException;

import com.example.sceneit.business.services.discovery.DiscoveryQueueService;
import com.example.sceneit.business.services.discovery.WeightedRecommendationStrategy;
import com.example.sceneit.business.services.questionnaire.QuestionnaireNotFoundException;
import com.example.sceneit.business.services.questionnaire.UserQuestionnaireService;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.CreateReviewRequest;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.session.SessionManager;

import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.LikePersistence;
import com.example.sceneit.persistence.interfaces.MovieRecommendationPersistence;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;
import com.example.sceneit.persistence.interfaces.UserQuestionnairePersistence;

import com.example.sceneit.persistence.reals.AccountPersistenceReal;
import com.example.sceneit.persistence.reals.LikePersistenceReal;
import com.example.sceneit.persistence.reals.ReviewPersistenceReal;
import com.example.sceneit.persistence.reals.UserQuestionnairePersistenceReal;

import com.example.sceneit.persistence.stubs.TMDBMovieFetcherStub;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieRecommendationPersistence;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@RunWith(AndroidJUnit4.class)
public class DiscoveryQueueServiceTest {
    private DiscoveryQueueService discoveryQueueService;
    private UserQuestionnaireService questionnaireService;
    private ReviewService reviewService;
    private ReviewPersistence reviewPersistence;
    private SessionManager sessionManager;

    private File testDatabase;
    private long accountId;

    private static final long INCEPTION_ID = 27205L;
    private static final long INTERSTELLAR_ID = 157336L;
    private static final long TENET_ID = 577922L;
    private static final long MATRIX_ID = 603L;
    private static final long TITANIC_ID = 597L;
    private static final long THE_NUN_ID = 439079L;

    private static final long SCI_FI_ID = 878L;
    private static final long ROMANCE_ID = 10749L;
    private static final long HORROR_ID = 27L;

    private final Clock fixedClock = Clock.fixed(
            Instant.parse("2026-12-01T12:00:00Z"), ZoneOffset.UTC);

    @Before
    public void setup(){

        Context appContext = getApplicationContext();

        // Creates separate test db to avoid modifying actual app db
        testDatabase = new File(appContext.getCacheDir(),
                "discovery_" + UUID.randomUUID() + ".db");

        Context context = new ContextWrapper(appContext){
            @Override
            public File getDatabasePath(String name){
                return testDatabase;
            }
        };

        // Initializes actual SQLite persistence
        AccountPersistence accountPersistence = new AccountPersistenceReal(context);
        UserQuestionnairePersistence questionnairePersistence = new UserQuestionnairePersistenceReal(context);
        reviewPersistence = new ReviewPersistenceReal(context);
        LikePersistence likePersistence = new LikePersistenceReal(context);

        // Creates test acc
        String username = "PopcornGoblin_" + UUID.randomUUID();

        Account account = new Account(
                null, username, "Certified Couch Critic", "PopcornOverPlot");

        accountId = accountPersistence.insert(account);

        assertTrue(accountId > 0);

        // Logs in test acc
        sessionManager = new SessionManager();
        sessionManager.startSession(new AccountInfo(
                accountId, username, "Certified Couch Critic"));

        // Initializes real business services
        questionnaireService = new UserQuestionnaireService(questionnairePersistence);
        reviewService = new ReviewService(reviewPersistence, likePersistence, fixedClock, sessionManager);

        // Using a stub as per grader feedback
        TmdbMovieFetcher fetcher = new TMDBMovieFetcherStub();
        TmdbMovieConverter converter = new TmdbMovieConverter();

        MovieRecommendationPersistence recommendationPersistence =
                new TmdbMovieRecommendationPersistence(fetcher, converter);

        // Initializes discovery queue w real strategy and persistence
        discoveryQueueService = new DiscoveryQueueService(
                questionnaireService,
                reviewService,
                sessionManager,
                recommendationPersistence,
                new WeightedRecommendationStrategy());
    }

    @After
    public void tearDown(){

        if (sessionManager!= null){
            sessionManager.endSession();
        }

        // Removes test db w/o affecting actual app db
        if (testDatabase!= null){
            SQLiteDatabase.deleteDatabase(testDatabase);
        }
    }

    // Checks recommendations based on saved questionnaire responses
    @Test
    public void generateQueue_validQuestionnaire_shouldReturnRankedMovies(){

        UserQuestionnaire questionnaire = new UserQuestionnaire(
                accountId,
                List.of(SCI_FI_ID),
                List.of(6193L),
                List.of(525L),
                List.of(INCEPTION_ID),
                List.of(HORROR_ID));

        questionnaireService.submitQuestionnaire(questionnaire);
        List<MoviePreview> results = discoveryQueueService.generateQueue(4);
        assertNotNull(results);
        assertEquals(4, results.size());
        assertEquals("Interstellar", results.get(0).getTitle());
        assertEquals("Tenet", results.get(1).getTitle());
        assertEquals("The Matrix", results.get(2).getTitle());
        assertEquals("Titanic", results.get(3).getTitle());

        // Excludes fav movies and disliked genres
        assertFalse(containsMovie(results, INCEPTION_ID));
        assertFalse(containsMovie(results, THE_NUN_ID));
    }

    // Checks if updated questionnaire affects recommendations
    @Test
    public void generateQueue_updatedQuestionnaire_shouldChangeRecommendations(){

        saveFavouriteGenre(SCI_FI_ID);
        List<MoviePreview> originalResults = discoveryQueueService.generateQueue(1);
        assertEquals(1, originalResults.size());
        assertEquals("The Matrix", originalResults.get(0).getTitle());
        // User changes fav genre from sci-fi to romance
        UserQuestionnaire updated = new UserQuestionnaire(
                accountId,
                List.of(ROMANCE_ID),
                List.of(),
                List.of(),
                List.of(),
                List.of());

        questionnaireService.updateQuestionnaire(updated);

        List<MoviePreview> updatedResults = discoveryQueueService.generateQueue(1);

        assertEquals(1, updatedResults.size());
        assertEquals("Titanic", updatedResults.get(0).getTitle());

        assertFalse(containsMovie(updatedResults, MATRIX_ID));
    }

    // Checks if a new positive review affects recommendations
    @Test
    public void generateQueue_positiveReview_shouldIncreaseMovieRanking(){
        saveFavouriteGenre(SCI_FI_ID);
        List<MoviePreview> originalResults = discoveryQueueService.generateQueue(1);
        assertEquals(1, originalResults.size());
        assertEquals("The Matrix", originalResults.get(0).getTitle());

        // Creates positive review in actual db
        reviewService.createReview(new CreateReviewRequest(
                INCEPTION_ID, 5, "Absolute cinema"));

        List<MoviePreview> updatedResults = discoveryQueueService.generateQueue(3);

        assertEquals(3, updatedResults.size());

        assertEquals("Interstellar", updatedResults.get(0).getTitle());
        assertEquals("Tenet", updatedResults.get(1).getTitle());
        assertEquals("The Matrix", updatedResults.get(2).getTitle());

        // Reviewed movie should not be recommended
        assertFalse(containsMovie(updatedResults, INCEPTION_ID));
    }

    // Checks if a negative review prevents related recommendations
    @Test
    public void generateQueue_negativeReview_shouldExcludeNegativeMovies(){

        saveFavouriteGenre(SCI_FI_ID);

        reviewService.createReview(new CreateReviewRequest(
                INCEPTION_ID, 1, "I want my time back"));

        List<MoviePreview> results = discoveryQueueService.generateQueue(5);

        assertNotNull(results);
        assertEquals(3, results.size());
        assertEquals("The Matrix", results.get(0).getTitle());

        // Negatively scored movies should not return through fallback
        assertFalse(containsMovie(results, INTERSTELLAR_ID));
        assertFalse(containsMovie(results, TENET_ID));

        // Reviewed movie should also be excluded
        assertFalse(containsMovie(results, INCEPTION_ID));

        // Eligible popular movies fill remaining slots
        assertTrue(containsMovie(results, TITANIC_ID));
        assertTrue(containsMovie(results, THE_NUN_ID));
    }

    // Checks if an updated rating affects recommendations
    @Test
    public void generateQueue_updatedReview_shouldChangeRecommendations(){

        saveFavouriteGenre(SCI_FI_ID);

        ReviewInfo review = reviewService.createReview(new CreateReviewRequest(
                INCEPTION_ID, 5, "Best movie ever"));

        List<MoviePreview> originalResults = discoveryQueueService.generateQueue(1);

        assertEquals(1, originalResults.size());
        assertEquals("Interstellar", originalResults.get(0).getTitle());

        // User changes their mind about the movie
        Review updatedReview = new Review(
                review.getId(),
                accountId,
                null,
                INCEPTION_ID,
                review.getCreatedAt(),
                fixedClock.instant().plusSeconds(60),
                1,
                "Never mind");

        // Updates review rating in actual db
        reviewPersistence.updateReview(updatedReview);

        List<MoviePreview> updatedResults = discoveryQueueService.generateQueue(1);

        assertEquals(1, updatedResults.size());
        assertEquals("The Matrix", updatedResults.get(0).getTitle());
    }

    // Checks exclusion of reviewed movies regardless of rating
    @Test
    public void generateQueue_reviewedMovies_shouldBeExcluded(){

        saveFavouriteGenre(SCI_FI_ID);

        reviewService.createReview(new CreateReviewRequest(
                INCEPTION_ID, 5, "Amazing movie"));

        reviewService.createReview(new CreateReviewRequest(
                INTERSTELLAR_ID, 3, "Pretty average"));

        reviewService.createReview(new CreateReviewRequest(
                TENET_ID, 1, "Too confusing"));

        List<MoviePreview> results = discoveryQueueService.generateQueue(10);

        assertNotNull(results);

        assertTrue(containsMovie(results, MATRIX_ID));

        // All reviewed movies should be excluded
        assertFalse(containsMovie(results, INCEPTION_ID));
        assertFalse(containsMovie(results, INTERSTELLAR_ID));
        assertFalse(containsMovie(results, TENET_ID));
    }

    // Checks if disliked genres saved in db are excluded
    @Test
    public void generateQueue_dislikedGenres_shouldBeExcluded(){

        UserQuestionnaire questionnaire = new UserQuestionnaire(
                accountId,
                List.of(SCI_FI_ID),
                List.of(),
                List.of(),
                List.of(),
                List.of(HORROR_ID));

        questionnaireService.submitQuestionnaire(questionnaire);

        List<MoviePreview> results = discoveryQueueService.generateQueue(10);

        assertNotNull(results);
        assertEquals(4, results.size());
        assertTrue(containsMovie(results, MATRIX_ID));
        assertTrue(containsMovie(results, INTERSTELLAR_ID));
        assertTrue(containsMovie(results, INCEPTION_ID));
        assertTrue(containsMovie(results, TITANIC_ID));

        // Horror movies should not return through fallback
        assertFalse(containsMovie(results, THE_NUN_ID));
    }

    // Checks fallback w questionnaire and review exclusions
    @Test
    public void generateQueue_insufficientCandidates_shouldUsePopularMovies(){

        UserQuestionnaire questionnaire = new UserQuestionnaire(
                accountId,
                List.of(SCI_FI_ID),
                List.of(),
                List.of(),
                List.of(INCEPTION_ID),
                List.of(HORROR_ID));

        questionnaireService.submitQuestionnaire(questionnaire);
        reviewService.createReview(new CreateReviewRequest(
                TENET_ID, 3, "Not bad"));

        List<MoviePreview> results = discoveryQueueService.generateQueue(3);

        assertNotNull(results);
        assertEquals(3, results.size());

        assertEquals("Interstellar", results.get(0).getTitle());
        assertEquals("The Matrix", results.get(1).getTitle());
        assertEquals("Titanic", results.get(2).getTitle());

        // Fallback should still respect exclusions
        assertFalse(containsMovie(results, INCEPTION_ID));
        assertFalse(containsMovie(results, TENET_ID));
        assertFalse(containsMovie(results, THE_NUN_ID));
    }

    // Checks if queue respects requested limit
    @Test
    public void generateQueue_validLimit_shouldNotExceedLimit(){

        saveFavouriteGenre(SCI_FI_ID);

        List<MoviePreview> results = discoveryQueueService.generateQueue(2);

        assertNotNull(results);
        assertEquals(2, results.size());
    }

    // Checks if queue returns unique movies
    @Test
    public void generateQueue_duplicateCandidates_shouldReturnUniqueMovies(){

        UserQuestionnaire questionnaire = new UserQuestionnaire(
                accountId,
                List.of(SCI_FI_ID),
                List.of(6193L),
                List.of(525L),
                List.of(),
                List.of());

        questionnaireService.submitQuestionnaire(questionnaire);

        List<MoviePreview> results = discoveryQueueService.generateQueue(10);

        assertNotNull(results);
        assertEquals(6, results.size());

        long uniqueMovieCount = results.stream()
                .map(MoviePreview::getMovieId)
                .distinct()
                .count();

        assertEquals((long) results.size(), uniqueMovieCount);
    }

    // Checks if acc requires completed questionnaire
    @Test
    public void generateQueue_missingQuestionnaire_shouldThrowError(){

        assertThrows(QuestionnaireNotFoundException.class,
                () -> discoveryQueueService.generateQueue(10));
    }

    // Checks if user must be logged in
    @Test
    public void generateQueue_userNotLoggedIn_shouldThrowError(){

        saveFavouriteGenre(SCI_FI_ID);

        sessionManager.endSession();

        assertThrows(AuthenticationException.class,
                () -> discoveryQueueService.generateQueue(10));
    }

    // Checks if invalid limit is rejected
    @Test
    public void generateQueue_invalidLimit_shouldThrowError(){

        saveFavouriteGenre(SCI_FI_ID);

        assertThrows(IllegalArgumentException.class,
                () -> discoveryQueueService.generateQueue(0));
    }

    // ==================== Helper Methods ====================

    // Saves questionnaire w one fav genre into db
    private void saveFavouriteGenre(long genreId){

        UserQuestionnaire questionnaire = new UserQuestionnaire(
                accountId,
                List.of(genreId),
                List.of(),
                List.of(),
                List.of(),
                List.of());

        questionnaireService.submitQuestionnaire(questionnaire);
    }

    // Checks if movie exists in recommendation queue
    private boolean containsMovie(List<MoviePreview> movies, long movieId){

        boolean found = false;

        for (MoviePreview movie : movies){
            if (movie.getMovieId() == movieId){
                found = true;
            }
        }

        return found;
    }
}
