package com.example.sceneit.business.services.integration_tests;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.services.search.MovieSearchService;
import com.example.sceneit.persistence.interfaces.MovieDiscoveryPersistence;

import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class MovieSearchServiceTest {

    @Test
    public void searchMovies_shouldMatchPartialSecondWord() {
        MovieDiscoveryPersistence discovery = mock(MovieDiscoveryPersistence.class);
        MoviePreview movie = mock(MoviePreview.class);
        when(movie.getTitle()).thenReturn("James Bond");

        // Setting up mock, case insensitive so doesnt matter what it receives
        when(discovery.searchMovies("james b", 1))
                .thenReturn(Collections.singletonList(movie));

        MovieSearchService service = new MovieSearchService(discovery);
        // This'll run the search as if the user typed James b
        List<MoviePreview> results = service.searchMovies("James b", 1, 10);

        assertEquals(1, results.size());
        assertEquals("James Bond", results.get(0).getTitle());
    }
    @Test
    public void searchMovies_shouldReturnEmptyWhenOnlyALaterWordMatches() {
        MovieDiscoveryPersistence discovery = mock(MovieDiscoveryPersistence.class);
        MoviePreview movie = mock(MoviePreview.class);
        when(movie.getTitle()).thenReturn("The Dark Knight");
        when(discovery.searchMovies("knight", 1))
                .thenReturn(Collections.singletonList(movie));

        MovieSearchService service = new MovieSearchService(discovery);
        List<MoviePreview> results = service.searchMovies("knight", 1, 10);

        assertEquals(0, results.size());
    }
}
