package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.dto.RecommendationCandidate;

import java.util.List;

// Retrieves movie candidates for personalized recommendation
public interface MovieRecommendationPersistence {

    List<RecommendationCandidate> getMoviesByGenreIds(List<Long> genreIds, int page);

    List<RecommendationCandidate> getMoviesByActorIds(List<Long> actorIds, int page);

    List<RecommendationCandidate> getMoviesByDirectorId(long directorId);

    List<RecommendationCandidate> getRecommendedMovies(long movieId, int page);

    // Gonna add this here just incase we don't get enough data for a personalized results
    List<RecommendationCandidate> getPopularMovies(int page);
}