package com.example.sceneit.business.services.integration_tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

//TODO: Redo this when BuildConfig is figured out
//import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.services.search.MovieSearchService;
import com.example.sceneit.persistence.interfaces.MovieDiscoveryPersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieDiscoveryPersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;

public class MovieSearchServiceTest {

    private MovieSearchService searchService;
    private MovieDb fightClub;
    public static int PAGE_MAX = 20;

    @Before
    public void setup(){
        String KEY = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJlMzdmZTk5YmE0YmVlYWY0NDY0NjNhMTMyYjIzYzQwNSIsIm5iZiI6MTc5MzgwNTgwMi4yNDQsInN1YiI6IjZhZWI0ZGVhMWEwYjI3ZWEzOWFhM2EzMyIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.14P1MkxmyI4vZ89_xo7LOsDKMZotyZ59Uncwgp2IgRM";
        TmdbMovieFetcher fetcher = new TmdbMovieFetcher(new TmdbApi(KEY));
        TmdbMovieConverter converter = new TmdbMovieConverter();
        MovieDiscoveryPersistence movieDiscoveryPersistence = new TmdbMovieDiscoveryPersistence(fetcher, converter);
        this.searchService = new MovieSearchService(movieDiscoveryPersistence);

        try
        {
            this.fightClub = fetcher.fetchMovieById(550); //Get the movie we are testing
        }
        catch (TmdbException e)
        {
            e.getMessage();
        }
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
        List<MoviePreview> results = searchService.searchMovies("Fight Club", 1, 1);

        assertNotNull(results);
        assertTrue(results.size() <= 1);
        MoviePreview movie = results.get(0);

        assertEquals(fightClub.getTitle(), movie.getTitle());
        assertEquals(fightClub.getOverview(), movie.getOverview());

        //Append part of the URL, since it is not included
        //But overall they are the same
        assertEquals("https://image.tmdb.org/t/p/w500" + fightClub.getPosterPath(), movie.getPosterUrl());
    }

    @Test
    public void searchMovies_valid_shouldReturnNoMoreThanFullPage(){
        //No matter the limit, a page only returns like 20 results max
        List<MoviePreview> results = searchService.searchMovies("The", 1, 999);
        assertNotNull(results);
        System.out.println(results.size());
        assertTrue(results.size() <= PAGE_MAX);
    }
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
