package com.example.sceneit.business.services.discovery;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.validators.ReviewValidators;
import com.example.sceneit.business.dto.RecommendationCandidate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class WeightedRecommendationStrategy implements RecommendationStrategy {
    // Questionnaire preferences
    private static final int FAV_GENRE_WEIGHT = 3;
    private static final int FAV_ACTOR_WEIGHT = 2;
    private static final int FAV_DIRECTOR_WEIGHT = 3;
    private static final int FAV_MOVIE_WEIGHT = 4;

    // To calc review weights
    private static final int MIN_RATING = ReviewValidators.RATING_MIN;
    private static final int MAX_RATING = ReviewValidators.RATING_MAX;;
    private static final int NEUTRAL_RATING = (MIN_RATING+MAX_RATING)/2;
    private static final int REVIEW_MULTIPLIER = 2;

    // Gets weight associated w/ questionnaire pref
    @Override
    public int getPreferenceWeight(Preference preference){
        Objects.requireNonNull(preference, "Preference cannot be null");

        switch (preference){
            case GENRE:
                return FAV_GENRE_WEIGHT;
            case ACTOR:
                return FAV_ACTOR_WEIGHT;
            case DIRECTOR:
                return FAV_DIRECTOR_WEIGHT;
            case MOVIE:
                return FAV_MOVIE_WEIGHT;

            default:
                throw new IllegalArgumentException("Invalid preference");
        }
    }

    // Calculates positive, negative or neutral weight based on user rating
    @Override
    public int getReviewWeight(int rating){
        if (rating < MIN_RATING || rating > MAX_RATING){
            throw new IllegalArgumentException("Invalid review rating");
        }
        return (rating-NEUTRAL_RATING) * REVIEW_MULTIPLIER;
    }

    // Combines, ranks and fills the recommendation queue
    @Override
    public List<MoviePreview> rankMovies(
            List<ScoredMovie> candidates,
            List<RecommendationCandidate> popularMovies,
            Set<Long> excludedMovieIds,
            List<Long> dislikedGenreIds,
            int limit){

        validateRankingArguments(candidates, popularMovies, excludedMovieIds, dislikedGenreIds, limit);
        Set<Long> dislikedGenres = new HashSet<>(dislikedGenreIds);
        Map<Long, ScoredMovie> combinedMovies = combineScores(candidates, excludedMovieIds, dislikedGenres);
        List<ScoredMovie> rankedMovies = sortMovies(combinedMovies);
        List<MoviePreview> recommendations = getPositiveRecommendations(rankedMovies, limit);

        // Fills remaining slots if queue is not full
        if (recommendations.size() < limit){
            addFallbackMovies(recommendations, popularMovies, combinedMovies.keySet(),
                    excludedMovieIds, dislikedGenres, limit);
        }
        return recommendations;
    }

    // Validates required args before ranking movies
    private void validateRankingArguments(
            List<ScoredMovie> candidates,
            List<RecommendationCandidate> popularMovies,
            Set<Long> excludedMovieIds,
            List<Long> dislikedGenreIds,
            int limit){

        Objects.requireNonNull(candidates, "Candidates cannot be null");
        Objects.requireNonNull(popularMovies, "Popular movies cannot be null");
        Objects.requireNonNull(excludedMovieIds, "Excluded movie ids cannot be null");
        Objects.requireNonNull(dislikedGenreIds, "Disliked genre ids cannot be null");

        if (limit <= 0){
            throw new IllegalArgumentException("Limit must be positive");
        }
    }

    // Combines scores of eligible candidates w/ matching movie ids
    private Map<Long, ScoredMovie> combineScores(List<ScoredMovie> candidates,
                                                 Set<Long> excludedMovieIds, Set<Long> dislikedGenreIds){

        Map<Long, ScoredMovie> combinedMovies = new LinkedHashMap<>();
        for (ScoredMovie scoredMovie : candidates){
            RecommendationCandidate candidate = scoredMovie.getCandidate();

            if (isEligible(candidate, excludedMovieIds, dislikedGenreIds)){
                combineMovieScore(combinedMovies, scoredMovie);
            }
        }
        return combinedMovies;
    }

    // Adds a new candidate or updates the score of an existing candidate
    private void combineMovieScore(Map<Long, ScoredMovie> combinedMovies, ScoredMovie scoredMovie){
        RecommendationCandidate candidate = scoredMovie.getCandidate();
        long movieId = candidate.getMovieId();
        ScoredMovie existing = combinedMovies.get(movieId);

        if (existing == null){
            combinedMovies.put(movieId, scoredMovie);
        } else {
            // Combines scores when movie appears from multiple sources
            int combinedScore = existing.getScore() + scoredMovie.getScore();
            combinedMovies.put(movieId, new ScoredMovie(candidate, combinedScore));
        }
    }

    // Sorts combined movies from highest to lowest score
    private List<ScoredMovie> sortMovies(Map<Long, ScoredMovie> combinedMovies) {
        List<ScoredMovie> rankedMovies = new ArrayList<>(combinedMovies.values());
        rankedMovies.sort(Comparator.comparingInt(ScoredMovie::getScore).reversed());
        return rankedMovies;
    }

    // Adds positively scored movies until queue reaches its limit
    private List<MoviePreview> getPositiveRecommendations(List<ScoredMovie> rankedMovies, int limit){
        List<MoviePreview> recommendations = new ArrayList<>();
        Iterator<ScoredMovie> iterator = rankedMovies.iterator();

        while (iterator.hasNext() && recommendations.size() < limit){
            ScoredMovie scoredMovie = iterator.next();
            // Only recommends movies w/ positive scores
            if (scoredMovie.getScore() > 0){
                recommendations.add(scoredMovie.getCandidate().getMovie());
            }
        }
        return recommendations;
    }

    // Checks if candidate is eligible for recommendation
    private boolean isEligible(RecommendationCandidate candidate,
                               Set<Long> excludedMovieIds, Set<Long> dislikedGenreIds){

        // Excludes reviewed and questionnaire fav movies
        if (excludedMovieIds.contains(candidate.getMovieId())){
            return false;
        }
        // Avoids unknown genres when user has disliked genres
        if (!dislikedGenreIds.isEmpty() && candidate.getGenreIds().isEmpty()){
            return false;
        }
        // Ensures candidate does not contain any disliked genres
        return Collections.disjoint(candidate.getGenreIds(), dislikedGenreIds);
    }

    // Fills remaining queue slots w/ eligible popular movies
    private void addFallbackMovies(
            List<MoviePreview> recommendations,
            List<RecommendationCandidate> popularMovies,
            Set<Long> scoredMovieIds,
            Set<Long> excludedMovieIds,
            Set<Long> dislikedGenreIds,
            int limit){

        // Prevents duplicates and previously rejected scored movies
        Set<Long> addedMovieIds = new HashSet<>(scoredMovieIds);
        Iterator<RecommendationCandidate> iterator = popularMovies.iterator();

        while (iterator.hasNext() && recommendations.size() < limit){
            RecommendationCandidate candidate = iterator.next();
            if (isEligible(candidate, excludedMovieIds, dislikedGenreIds)
                    && addedMovieIds.add(candidate.getMovieId())){
                recommendations.add(candidate.getMovie());
            }
        }
    }
}