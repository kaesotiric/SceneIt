package com.example.sceneit.business.services.movie;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.services.search.MovieRetrievalServiceException;
import com.example.sceneit.business.services.search.MovieRetrievalServiceException.Field;
import com.example.sceneit.persistence.tmdbAPI.MovieRetrievalException;
import com.example.sceneit.persistence.interfaces.MovieDiscoveryPersistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Home page and browsing. This should work on validating and limiting movie results
public class HomeDiscoveryService {
    private final MovieDiscoveryPersistence discoveryPersistence;

    public HomeDiscoveryService(MovieDiscoveryPersistence discoveryPersistence) {
        this.discoveryPersistence = Objects.requireNonNull(discoveryPersistence);
    }

    // Get popular movies from requested page w given limit. So limit is how many movies we want to show in our home page
    public List<MoviePreview> getPopularMovies(int page, int limit) {
        validateRequest(page, limit);
        try {
            return limitResults(discoveryPersistence.getPopularMovies(page), limit);
        } catch (MovieRetrievalException e) {
            throw new MovieRetrievalServiceException(Field.POPULAR, "Unable to load popular movies.", e);
        }
    }

    public List<MoviePreview> getNowPlayingMovies(int page, int limit) {
        validateRequest(page, limit);
        try {
            return limitResults(discoveryPersistence.getNowPlayingMovies(page), limit);
        } catch (MovieRetrievalException e) {
            throw new MovieRetrievalServiceException(Field.NOW_PLAYING, "Unable to load now playing movies.", e);
        }
    }

    public List<MoviePreview> getUpcomingMovies(int page, int limit) {
        validateRequest(page, limit);
        try {
            return limitResults(discoveryPersistence.getUpcomingMovies(page), limit);
        } catch (MovieRetrievalException e) {
            throw new MovieRetrievalServiceException(Field.UPCOMING, "Unable to load upcoming movies.", e);
        }
    }


    // Reject invalid requests before calling persistence
    private void validateRequest(int page, int limit) {
        if (page < 1) {
            throw new IllegalArgumentException("Page must be at least 1");
        }
        if (limit < 1) {
            throw new IllegalArgumentException("Limit must be at least 1");
        }
    }

    // Return up to the requested limit without changing the orig list
    private List<MoviePreview> limitResults(List<MoviePreview> movies, int limit) {
        int end = Math.min(movies.size(), limit);
        return new ArrayList<>(movies.subList(0, end));
    }
}
