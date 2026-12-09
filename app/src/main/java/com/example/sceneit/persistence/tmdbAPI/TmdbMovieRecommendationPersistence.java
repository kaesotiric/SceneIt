package com.example.sceneit.persistence.tmdbAPI;

import com.example.sceneit.business.dto.RecommendationCandidate;
import com.example.sceneit.persistence.interfaces.MovieRecommendationPersistence;

import java.util.List;
import java.util.Objects;

import uk.co.conoregan.themoviedbapi.tools.TmdbException;

/**
 * Retrieves movie recommendation candidates from tmdb
 * Delegates API requests to fetcher and converts results into
 * RecommendationCandidate obj for business layer
 */
public class TmdbMovieRecommendationPersistence implements MovieRecommendationPersistence {
    private final TmdbMovieFetcher fetcher;
    private final TmdbMovieConverter converter;

    public TmdbMovieRecommendationPersistence(TmdbMovieFetcher fetcher,
            TmdbMovieConverter converter) {

        this.fetcher = Objects.requireNonNull(fetcher);
        this.converter = Objects.requireNonNull(converter);
    }

    // Retrieves candidates matching any of the given genre ids
    @Override
    public List<RecommendationCandidate> getMoviesByGenreIds(List<Long> genreIds, int page) {

        try {
            return converter.convertToRecommendationCandidates(fetcher
                    .fetchMoviesByGenreIds(genreIds, page));
        } catch (TmdbException e){
            throw new MovieRetrievalException("Unable to retrieve movies by genre", e);
        }
    }

    // Retrieves candidates starring any of the given actors
    @Override
    public List<RecommendationCandidate> getMoviesByActorIds(
            List<Long> actorIds, int page) {

        try {
            return converter.convertToRecommendationCandidates(
                    fetcher.fetchMoviesByActorIds(actorIds, page));
        } catch (TmdbException e) {
            throw new MovieRetrievalException("Unable to retrieve movies by actor", e);
        }
    }

    // Retrieves movies directed by the given director
    @Override
    public List<RecommendationCandidate> getMoviesByDirectorId(long directorId) {

        try {
            return converter.convertDirectorMovies(fetcher
                    .fetchMoviesByDirectorId(directorId)); // Uses a separate converter since results come from movie credits
        } catch (TmdbException e) {
            throw new MovieRetrievalException("Unable to retrieve movies by director", e);
        }
    }

    // Retrieves movies recommended by tmdb based on a given movie id
    @Override
    public List<RecommendationCandidate> getRecommendedMovies(
            long movieId, int page) {

        try {
            return converter.convertToRecommendationCandidates(
                    fetcher.fetchRecommendedMovies(movieId, page));
        } catch (TmdbException e) {
            throw new MovieRetrievalException("Unable to retrieve recommended movies", e);
        }
    }

    // Retrieves popular movies to provide additional candidates
    @Override
    public List<RecommendationCandidate> getPopularMovies(int page) {

        try {
            return converter.convertToRecommendationCandidates(fetcher.fetchPopularMovies(page));
        } catch (TmdbException e) {
            throw new MovieRetrievalException("Unable to retrieve popular movies", e);
        }
    }
}