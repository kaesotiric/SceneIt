package com.example.sceneit.business.services.discovery;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.business.dto.RecommendationCandidate;
import com.example.sceneit.business.services.discovery.RecommendationStrategy.Preference;
import com.example.sceneit.business.services.questionnaire.UserQuestionnaireService;
import com.example.sceneit.business.services.review.ReviewService;
import com.example.sceneit.business.services.review.dto.ReviewInfo;
import com.example.sceneit.business.services.review.dto.ReviewInfoWithParent;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.MovieRecommendationPersistence;
import com.example.sceneit.business.services.questionnaire.QuestionnaireNotFoundException;
import com.example.sceneit.persistence.tmdbAPI.MovieRetrievalException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class DiscoveryQueueService {
    private static final int DEFAULT_PAGE = 1;
    private static final int MAX_REVIEWED_MOVIES = 10;
    private static final int MAX_FALLBACK_PAGES = 3;
    private final UserQuestionnaireService questionnaireService;
    private final ReviewService reviewService;
    private final SessionManager sessionManager;
    private final MovieRecommendationPersistence recommendationPersistence;
    private final RecommendationStrategy strategy;

    public DiscoveryQueueService(
            UserQuestionnaireService questionnaireService,
            ReviewService reviewService,
            SessionManager sessionManager,
            MovieRecommendationPersistence recommendationPersistence,
            RecommendationStrategy strategy){

        this.questionnaireService = Objects.requireNonNull(questionnaireService);
        this.reviewService = Objects.requireNonNull(reviewService);
        this.sessionManager = Objects.requireNonNull(sessionManager);
        this.recommendationPersistence = Objects.requireNonNull(recommendationPersistence);
        this.strategy = Objects.requireNonNull(strategy);
    }

    // Generates personalized recommendations for current acc
    public List<MoviePreview> generateQueue(int limit){
        if (limit < 1) {
            throw new IllegalArgumentException("Limit must be at least 1");
        }

        long accountId = sessionManager.getRequiredCurrentAccount().getId();
        UserQuestionnaire questionnaire = questionnaireService.getQuestionnaire(accountId);

        if (questionnaire == null) {
            throw new QuestionnaireNotFoundException("Questionnaire has not been completed");
        }

        List<ReviewInfo> reviews = getMovieReviews(accountId);
        Set<Long> excludedMovieIds = getExcludedMovieIds(questionnaire, reviews);
        List<ScoredMovie> candidates = new ArrayList<>();

        // Stores related movies to avoid repeated tmdb requests
        Map<Long, List<RecommendationCandidate>> relatedMoviesCache = new HashMap<>();
        try {
            addQuestionnaireCandidates(questionnaire, candidates, relatedMoviesCache);
            addReviewCandidates(reviews, candidates, relatedMoviesCache);

            List<RecommendationCandidate> popularMovies = new ArrayList<>();
            List<MoviePreview> recommendations = strategy.rankMovies(
                    candidates,
                    popularMovies,
                    excludedMovieIds,
                    questionnaire.getDislikedGenreIds(),
                    limit
            );

            // Retrieves popular movies if queue is not full
            for (int page = 1; page <= MAX_FALLBACK_PAGES && recommendations.size() < limit; page++) {
                popularMovies.addAll(recommendationPersistence.getPopularMovies(page));
                recommendations = strategy.rankMovies(
                        candidates,
                        popularMovies,
                        excludedMovieIds,
                        questionnaire.getDislikedGenreIds(),
                        limit
                );
            }
            return recommendations;
        } catch (MovieRetrievalException  e){
            throw new DiscoveryQueueRetrievalException("Unable to generate personalized recommendations", e);
        }
    }

    // Retrieves candidates based on questionnaire responses
    private void addQuestionnaireCandidates(
            UserQuestionnaire questionnaire,
            List<ScoredMovie> candidates,
            Map<Long, List<RecommendationCandidate>> relatedMoviesCache) {

        // Retrieves movies matching fav genres
        if (!questionnaire.getFavouriteGenreIds().isEmpty()) {

            addCandidates(
                    candidates,
                    recommendationPersistence.getMoviesByGenreIds(
                            questionnaire.getFavouriteGenreIds(),
                            DEFAULT_PAGE
                    ),
                    strategy.getPreferenceWeight(Preference.GENRE)
            );
        }

        // Retrieves movies matching fav actors
        if (!questionnaire.getFavouriteActorIds().isEmpty()) {

            addCandidates(
                    candidates,
                    recommendationPersistence.getMoviesByActorIds(
                            questionnaire.getFavouriteActorIds(),
                            DEFAULT_PAGE
                    ),
                    strategy.getPreferenceWeight(Preference.ACTOR)
            );
        }

        // Retrieves movies directed by fav directors
        for (Long directorId: questionnaire.getFavouriteDirectorIds()) {

            addCandidates(
                    candidates,
                    recommendationPersistence.getMoviesByDirectorId(directorId),
                    strategy.getPreferenceWeight(Preference.DIRECTOR)
            );
        }

        // Retrieves movies related to fav movies
        for (Long movieId: questionnaire.getFavouriteMovieIds()) {

            addCandidates(
                    candidates,
                    getRelatedMovies(movieId, relatedMoviesCache),
                    strategy.getPreferenceWeight(Preference.MOVIE)
            );
        }
    }

    // Retrieves candidates based on recent movie reviews, stops whe no more reviews to process
    private void addReviewCandidates(List<ReviewInfo> reviews,
                                     List<ScoredMovie> candidates,
                                     Map<Long, List<RecommendationCandidate>> relatedMoviesCache) {

        Set<Long> processedMovieIds = new HashSet<>();
        Iterator<ReviewInfo> iterator = reviews.iterator();

        while (iterator.hasNext() && processedMovieIds.size() < MAX_REVIEWED_MOVIES){
            ReviewInfo review = iterator.next();
            long movieId = review.getMovieId();
            // Only processes most recent review for each movie
            if (processedMovieIds.add(movieId)){
                Integer rating = review.getRating();
                // Only processes reviews w a rating
                if (rating != null){
                    int weight = strategy.getReviewWeight(rating);
                    // Avoids unnecessary tmdb requests for neutral ratings
                    if (weight != 0){
                        addCandidates(candidates, getRelatedMovies(movieId, relatedMoviesCache), weight);
                    }
                }
            }
        }
    }

    // Retrieves actual movie reviews and ignores comments
    private List<ReviewInfo> getMovieReviews(long accountId) {
        List<ReviewInfoWithParent> allReviews = reviewService.getAllReviewsByAccountId();
        List<ReviewInfo> movieReviews = new ArrayList<>();

        for (ReviewInfoWithParent reviewWithParent : allReviews) {
            ReviewInfo review = reviewWithParent.getReviewInfo();

            if (review.getMovieId() != null
                    && review.getAccountId() == accountId) {
                movieReviews.add(review);
            }
        }

        // Sorts reviews from newest to oldest
        movieReviews.sort(Comparator.comparing(ReviewInfo::getCreatedAt).reversed());
        return movieReviews;
    }

    // Collects ids of movies that should not appear in queue
    private Set<Long> getExcludedMovieIds(
            UserQuestionnaire questionnaire,
            List<ReviewInfo> reviews){

        Set<Long> excludedMovieIds = new HashSet<>(questionnaire.getFavouriteMovieIds());
        // Excludes all reviewed movies regardless of rating
        for (ReviewInfo review: reviews){
            excludedMovieIds.add(review.getMovieId());
        }
        return excludedMovieIds;
    }

    // Retrieves related movies or reuses cached results
    private List<RecommendationCandidate> getRelatedMovies(
            long movieId,
            Map<Long, List<RecommendationCandidate>> relatedMoviesCache) {

        if (!relatedMoviesCache.containsKey(movieId)) {
            relatedMoviesCache.put(movieId, recommendationPersistence.getRecommendedMovies(movieId, DEFAULT_PAGE));
        }

        return relatedMoviesCache.get(movieId);
    }

    // Adds candidates w/ their assigned weight
    private void addCandidates(
            List<ScoredMovie> candidates,
            List<RecommendationCandidate> movies,
            int weight) {

        Set<Long> batchMovieIds = new HashSet<>();
        for (RecommendationCandidate movie: movies){
            // Prevents duplicate scores within same batch
            if (batchMovieIds.add(movie.getMovieId())) {
                candidates.add(new ScoredMovie(movie, weight));
            }
        }
    }
}