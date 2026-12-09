package com.example.sceneit.business.services.discovery;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.dto.RecommendationCandidate;

import java.util.List;
import java.util.Set;

public interface RecommendationStrategy {

    enum Preference{
        GENRE,
        ACTOR,
        DIRECTOR,
        MOVIE
    }

    int getPreferenceWeight(Preference preference);

    int getReviewWeight(int rating);

    List<MoviePreview> rankMovies(
            List<ScoredMovie> candidates,
            List<RecommendationCandidate> popularMovies,
            Set<Long> excludedMovieIds,
            List<Long> dislikedGenreIds,
            int limit
    );
}