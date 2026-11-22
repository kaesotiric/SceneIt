package com.example.sceneit.business.services.search;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.persistence.tmdbAPI.MovieRetrievalException;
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

    // Searches movies and ignore case for NOW LOL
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

    // This would allow it so match start at any word and not just the beginning
    private boolean matchesWordPrefixes(String title, String query) {
        String[] titleWords = title.split("\\s+");
        String[] searchWords = query.split("\\s+");
        boolean matches = false;
        // Check pos with enough words left to match the whole query
        int lastStart = titleWords.length - searchWords.length;

        // Checks each word till a mismatch is found
        for (int start = 0; start <= lastStart && !matches; start++) {
            int i = 0;
            while(i < searchWords.length && titleWords[start+i].startsWith(searchWords[i])){
                i++;
            }
            matches = i == searchWords.length;
        }
        return matches;
    }

}
