package com.example.sceneit.business.services.search;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.persistence.MovieRetrievalException;
import com.example.sceneit.business.services.search.MovieRetrievalServiceException.Field;
import com.example.sceneit.persistence.interfaces.MovieDiscoveryPersistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

// Handles basic movie searching and validation
public class MovieSearchService {
    private final MovieDiscoveryPersistence discoveryPersistence;

    public MovieSearchService(MovieDiscoveryPersistence discoveryPersistence) {
        this.discoveryPersistence = Objects.requireNonNull(discoveryPersistence);
    }

    // Searches movies and sorts by title word prefix
    public List<MoviePreview> searchMovies(String title, int page, int limit) {
        if (page < 1 || limit < 1) {
            throw new IllegalArgumentException("Page and limit must be at least 1");
        }
        List<MoviePreview> results = new ArrayList<>();
        if (title != null && !title.trim().isEmpty()) {
            String searchTitle = title.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT); // Remove white space and make case insensitive
            List<MoviePreview> movies;
            try {
                movies = discoveryPersistence.searchMovies(searchTitle, page);
            } catch (MovieRetrievalException e) {
                throw new MovieRetrievalServiceException(Field.SEARCH, "Unable to search movies.", e);
            }
            for (MoviePreview movie : movies) {
                String movieTitle = movie.getTitle().trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
                String normalizedTitle = movieTitle.replaceFirst("^the\\s+", "");
                // Keeps movies that match either version of title
                if (matchesWordPrefixes(movieTitle, searchTitle) || matchesWordPrefixes(normalizedTitle, searchTitle)) {
                    results.add(movie);
                }
            }
        }
        int end = Math.min(results.size(), limit);
        return new ArrayList<>(results.subList(0, end));
    }

    // Checks whether the search words match the beginning of title words
    private boolean matchesWordPrefixes(String title, String query) {
        String[] titleWords = title.split("\\s+");
        String[] searchWords = query.split("\\s+");
        boolean matches = searchWords.length <= titleWords.length;

        // Checks each word till a mismatch is found
        for (int i = 0; i < searchWords.length && matches; i++) {
            if (!titleWords[i].startsWith(searchWords[i])) {
                matches = false;
            }
        }
        return matches;
    }
}
