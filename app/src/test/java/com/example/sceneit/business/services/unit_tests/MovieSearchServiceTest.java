package com.example.sceneit.business.services.unit_tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.services.search.MovieSearchService;
import com.example.sceneit.persistence.interfaces.MovieDiscoveryPersistence;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MovieSearchServiceTest {
    private MovieSearchService searchService;
    private MovieDiscoveryPersistence movieDb;

    private List<MoviePreview> previewTest;

    @Before
    public void setup(){
        this.movieDb = mock(MovieDiscoveryPersistence.class);
        this.searchService = new MovieSearchService(movieDb);
        previewTest = new ArrayList<>();
        previewTest.add(new MoviePreview(550L, "Fight Club", "Don't talk about it", "example.net", 8.4));
    }

    @Test
    public void searchMovies_invalidLimit_shouldThrowError(){
        assertThrows(IllegalArgumentException.class, () -> searchService.searchMovies("Title", 1, -1));
    }

    @Test
    public void searchMovies_invalidPage_shouldThrowError(){
        assertThrows(IllegalArgumentException.class, () -> searchService.searchMovies("Title", -1, 2));
    }

    @Test
    public void searchMovies_nullTitle_shouldReturnEmptyList(){
        List<MoviePreview> list = searchService.searchMovies(null, 1, 1);
        assertNotNull(list);
        assertEquals(0, list.size());
    }

    @Test
    public void searchMovies_validInput_shouldReturnCorrectInfo(){
        when(movieDb.searchMovies(anyString(), anyInt())).thenReturn(previewTest);

        String title = "Fight Club";
        Double rating = 8.4;
        String overview = "Don't talk about it";
        String url = "example.net";
        Integer page = 1;
        int limit = 1;

        List<MoviePreview> results = searchService.searchMovies("Fight Club", page, limit);

        ArgumentCaptor<String> titleCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Integer> pageCaptor = ArgumentCaptor.forClass(Integer.class);

        verify(movieDb).searchMovies(titleCaptor.capture(), pageCaptor.capture());

        //Check values passed to persistence
        assertEquals(title.toLowerCase(), titleCaptor.getValue());
        assertEquals(page, pageCaptor.getValue());

        //Check return
        assertNotNull(results);
        assertTrue(results.size() <= limit);

        MoviePreview movie = results.get(0);
        assertEquals(title, movie.getTitle());
        assertEquals(rating, movie.getRating());
        assertEquals(overview, movie.getOverview());
        assertEquals(url, movie.getPosterUrl());
    }

    @Test
    public void searchMovies_shouldMatchPartialSecondWord() {
        MoviePreview movie = new MoviePreview(1L, "James Bond", "Overview", "example.net", 8.0);

        // Setting up mock, case insensitive so doesnt matter what it receives
        when(movieDb.searchMovies("james b", 1)).thenReturn(Collections.singletonList(movie));

        // This'll run the search as if the user typed James b
        List<MoviePreview> results = searchService.searchMovies("James b", 1, 10);

        assertEquals(1, results.size());
        assertEquals("James Bond", results.get(0).getTitle());

        // Checks that the lowercase query was passed to persistence
        verify(movieDb).searchMovies("james b", 1);
    }

    @Test
    public void searchMovies_shouldMatchAnyOtherWord() {
        MoviePreview movie = new MoviePreview(2L, "The Dark Knight", "Overview", "example.net", 9.0);

        // Mock to return a movie containing search query
        when(movieDb.searchMovies("knight", 1)).thenReturn(Collections.singletonList(movie));

        // This'll run the search as if the user typed a word from the middle or end of the title doesnt matter
        List<MoviePreview> results = searchService.searchMovies("knight", 1, 10);

        assertEquals(1, results.size());
        assertEquals("The Dark Knight", results.get(0).getTitle());

        // Checks that the correct query was passed to persistence
        verify(movieDb).searchMovies("knight", 1);
    }
}
