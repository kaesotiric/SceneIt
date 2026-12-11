package com.example.sceneit.business.services.unit_tests;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.dto.RecommendationCandidate;
import com.example.sceneit.business.services.discovery.RecommendationStrategy;
import com.example.sceneit.business.services.discovery.RecommendationStrategy.Preference;
import com.example.sceneit.business.services.discovery.ScoredMovie;
import com.example.sceneit.business.services.discovery.WeightedRecommendationStrategy;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class WeightedRecommendationStrategyTest {
    private RecommendationStrategy strategy;

    private RecommendationCandidate interstellar;
    private RecommendationCandidate hungerGames;
    private RecommendationCandidate inception;
    private RecommendationCandidate howToLoseAGuy;

    @Before
    public void setUp(){
        strategy = new WeightedRecommendationStrategy();
        // Someone with great taste!
        interstellar = createCandidate(157336L, "Interstellar", List.of(878L, 12L, 18L));
        hungerGames = createCandidate(70160L, "The Hunger Games", List.of(878L, 12L, 14L));
        inception = createCandidate(27205L, "Inception", List.of(28L, 878L, 12L));
        howToLoseAGuy = createCandidate(9919L, "How to Lose a Guy in 10 Days", List.of(35L, 10749L));
    }

    // Checks weights associated w/ questionnaire pref
    @Test
    public void getPreferenceWeight_shouldReturnCorrectWeight(){
        assertEquals(3, strategy.getPreferenceWeight(Preference.GENRE));
        assertEquals(2, strategy.getPreferenceWeight(Preference.ACTOR));
        assertEquals(3, strategy.getPreferenceWeight(Preference.DIRECTOR));
        assertEquals(4, strategy.getPreferenceWeight(Preference.MOVIE));
    }

    // Checks positive, negative and neutral review weights
    @Test
    public void getReviewWeight_shouldReturnCorrectWeight(){
        assertEquals(-4, strategy.getReviewWeight(1));
        assertEquals(-2, strategy.getReviewWeight(2));
        assertEquals(0, strategy.getReviewWeight(3));
        assertEquals(2, strategy.getReviewWeight(4));
        assertEquals(4, strategy.getReviewWeight(5));
    }

    // Checks if movies w higher scores are recommended first
    @Test
    public void rankMovies_shouldSortMoviesByScore(){
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(howToLoseAGuy, 2),
                new ScoredMovie(inception, 10),
                new ScoredMovie(hungerGames, 7)
        );

        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(), Set.of(), List.of(), 10);

        assertEquals(3, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        assertEquals("The Hunger Games", results.get(1).getTitle());
        assertEquals("How to Lose a Guy in 10 Days", results.get(2).getTitle());
    }

    // Inception appears from multiple recommendation sources
    @Test
    public void rankMovies_shouldCombineDuplicateMovieScores(){
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(inception, strategy.getPreferenceWeight(Preference.GENRE)),
                new ScoredMovie(interstellar, 6),
                new ScoredMovie(inception, strategy.getPreferenceWeight(Preference.MOVIE)),
                new ScoredMovie(inception, strategy.getPreferenceWeight(Preference.ACTOR))
        );

        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(), Set.of(), List.of(), 10);

        // Inception should appear once w/ combined score of 9
        assertEquals(2, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        assertEquals("Interstellar", results.get(1).getTitle());
    }

    // Excludes previously reviewed movies regardless of score
    @Test
    public void rankMovies_shouldExcludeReviewedMovies(){
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(inception, 100),
                new ScoredMovie(hungerGames, 5),
                new ScoredMovie(interstellar, 10)
        );

        Set<Long> reviewedMovieIds = Set.of(inception.getMovieId(), interstellar.getMovieId());
        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(), reviewedMovieIds, List.of(), 10);

        assertEquals(1, results.size());
        assertEquals("The Hunger Games", results.get(0).getTitle());
    }

    // User dislikes drama and romance
    @Test
    public void rankMovies_shouldExcludeDislikedGenres(){
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(interstellar, 15),
                new ScoredMovie(howToLoseAGuy, 20),
                new ScoredMovie(inception, 5)
        );

        List<Long> dislikedGenreIds = List.of(18L, 10749L);

        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(), Set.of(), dislikedGenreIds, 10);

        assertEquals(1, results.size());
        assertEquals("Inception", results.get(0).getTitle());
    }

    // Checks if a negative review weight affects ranking
    @Test
    public void rankMovies_shouldLowerRankingWithNegativeReviewWeight(){
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(inception, 3),
                new ScoredMovie(inception, 4),
                new ScoredMovie(inception, strategy.getReviewWeight(1)),
                new ScoredMovie(interstellar, 5)
        );

        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(), Set.of(), List.of(), 10);

        // Inception score decreases from 7 to 3
        assertEquals(2, results.size());
        assertEquals("Interstellar", results.get(0).getTitle());
        assertEquals("Inception", results.get(1).getTitle());
    }

    // Checks if a positive review weight improves ranking
    @Test
    public void rankMovies_shouldImproveRankingWithPositiveReviewWeight(){
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(hungerGames, 3),
                new ScoredMovie(inception, 5),
                new ScoredMovie(hungerGames, strategy.getReviewWeight(5))
        );

        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(), Set.of(), List.of(), 10);

        // The Hunger Games score increases from 3 to 7
        assertEquals(2, results.size());
        assertEquals("The Hunger Games", results.get(0).getTitle());
        assertEquals("Inception", results.get(1).getTitle());
    }

    // Checks if negative and neutral scores are excluded
    @Test
    public void rankMovies_shouldExcludeNonPositiveScores(){
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(howToLoseAGuy, 3),
                new ScoredMovie(howToLoseAGuy, -4),
                new ScoredMovie(interstellar, 4),
                new ScoredMovie(interstellar, -4),
                new ScoredMovie(inception, 5)
        );

        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(), Set.of(), List.of(), 10);

        // Romance movie has score of -1 and Interstellar has score of 0
        assertEquals(1, results.size());
        assertEquals("Inception", results.get(0).getTitle());
    }

    // Fills remaining queue slots w/ popular movies
    @Test
    public void rankMovies_shouldFillRemainingSlotsWithPopularMovies(){

        List<ScoredMovie> candidates = List.of(new ScoredMovie(inception, 5));
        List<RecommendationCandidate> popularMovies = List.of(
                inception, interstellar, hungerGames, howToLoseAGuy);
        List<MoviePreview> results = strategy.rankMovies(
                candidates, popularMovies, Set.of(), List.of(), 3);

        // Inception should not be added twice
        assertEquals(3, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        assertEquals("Interstellar", results.get(1).getTitle());
        assertEquals("The Hunger Games", results.get(2).getTitle());
    }

    // Checks if fallback movies follow the same exclusion rules
    @Test
    public void rankMovies_shouldExcludeUnwantedFallbackMovies(){
        List<ScoredMovie> candidates = List.of(new ScoredMovie(hungerGames, -4));
        List<RecommendationCandidate> popularMovies = List.of(
                hungerGames, interstellar, howToLoseAGuy, inception);
        Set<Long> reviewedMovieIds = Set.of(interstellar.getMovieId());
        List<MoviePreview> results = strategy.rankMovies(
                candidates, popularMovies, reviewedMovieIds, List.of(10749L), 10);

        // Excludes negative scores, reviewed movies and disliked genres
        assertEquals(1, results.size());
        assertEquals("Inception", results.get(0).getTitle());
    }

    // Prevents duplicate movies from being added through fallback
    @Test
    public void rankMovies_shouldPreventDuplicatePopularMovies(){
        List<RecommendationCandidate> popularMovies = List.of(
                inception, inception, interstellar, interstellar, hungerGames);
        List<MoviePreview> results = strategy.rankMovies(
                List.of(), popularMovies, Set.of(), List.of(), 10);

        assertEquals(3, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        assertEquals("Interstellar", results.get(1).getTitle());
        assertEquals("The Hunger Games", results.get(2).getTitle());
    }

    // Checks if popular movies are used w/o personalized candidates
    @Test
    public void rankMovies_shouldUsePopularMoviesWithoutPersonalizedCandidates(){
        List<RecommendationCandidate> popularMovies = List.of(
                interstellar, inception, hungerGames);
        List<MoviePreview> results = strategy.rankMovies(
                List.of(), popularMovies, Set.of(), List.of(), 10);

        assertEquals(3, results.size());
        assertEquals("Interstellar", results.get(0).getTitle());
        assertEquals("Inception", results.get(1).getTitle());
        assertEquals("The Hunger Games", results.get(2).getTitle());
    }

    // Excludes movies w/ unknown genres if user has disliked genres
    @Test
    public void rankMovies_shouldExcludeUnknownGenresWhenDislikesExist(){
        RecommendationCandidate mysteryMovie = createCandidate(99999L, "Mystery Movie", List.of());
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(mysteryMovie, 10),
                new ScoredMovie(inception, 5)
        );
        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(), Set.of(), List.of(18L), 10);

        assertEquals(1, results.size());
        assertEquals("Inception", results.get(0).getTitle());
    }

    // Checks if recommendations respect requested limit
    @Test
    public void rankMovies_shouldRespectRecommendationLimit(){
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(inception, 10),
                new ScoredMovie(hungerGames, 8),
                new ScoredMovie(interstellar, 5)
        );
        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(howToLoseAGuy), Set.of(), List.of(), 2);

        assertEquals(2, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        assertEquals("The Hunger Games", results.get(1).getTitle());
    }

    // Returns empty list if all candidates are excluded
    @Test
    public void rankMovies_shouldReturnEmptyListWhenNoEligibleMovies(){
        List<ScoredMovie> candidates = List.of(
                new ScoredMovie(interstellar, 10),
                new ScoredMovie(howToLoseAGuy, -4)
        );
        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(), Set.of(), List.of(18L), 10);

        assertTrue(results.isEmpty());
    }

    // Returns available movies if there are not enough to fill queue
    @Test
    public void rankMovies_shouldReturnAvailableMoviesWhenQueueIsNotFull(){
        List<ScoredMovie> candidates = List.of(new ScoredMovie(inception, 5));
        List<MoviePreview> results = strategy.rankMovies(
                candidates, List.of(hungerGames), Set.of(), List.of(), 20);

        assertEquals(2, results.size());
        assertEquals("Inception", results.get(0).getTitle());
        assertEquals("The Hunger Games", results.get(1).getTitle());
    }

    // Checks if rating below 1 throws an exception
    @Test
    public void getReviewWeight_shouldThrowExceptionWhenRatingIsTooLow(){
        assertThrows(IllegalArgumentException.class, () -> strategy.getReviewWeight(0));
    }

    // Checks if rating above 5 throws an exception
    @Test
    public void getReviewWeight_shouldThrowExceptionWhenRatingIsTooHigh(){
        assertThrows(IllegalArgumentException.class, () -> strategy.getReviewWeight(6));
    }

    // Checks if queue limit of 0 throws an exception
    @Test
    public void rankMovies_shouldThrowExceptionWhenLimitIsZero(){
        assertThrows(IllegalArgumentException.class, () ->
                strategy.rankMovies(List.of(), List.of(), Set.of(), List.of(), 0));
    }

    // Checks if negative queue limit throws an exception
    @Test
    public void rankMovies_shouldThrowExceptionWhenLimitIsNegative(){
        assertThrows(IllegalArgumentException.class, () ->
                strategy.rankMovies(List.of(), List.of(), Set.of(), List.of(), -5));
    }
    // Creates recommendation candidate w/o calling tmdb
    private RecommendationCandidate createCandidate(long movieId, String title, List<Long> genreIds){
        MoviePreview movie = new MoviePreview(movieId, title, "Movie overview", null, 8.0);
        return new RecommendationCandidate(movie, genreIds);
    }
}