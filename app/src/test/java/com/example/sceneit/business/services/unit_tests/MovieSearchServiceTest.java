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
}
