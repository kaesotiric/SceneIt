package com.example.sceneit.business.services.integration_tests;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.services.movie.HomeDiscoveryService;
import com.example.sceneit.persistence.interfaces.MovieDiscoveryPersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieDiscoveryPersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import uk.co.conoregan.themoviedbapi.TmdbApi;

public class HomeDiscoveryServiceTest {

    private HomeDiscoveryService homeDiscoveryService;

    @Before
    public void setup(){
        String KEY = BuildConfig.TMDB_READ_TOKEN;
        TmdbApi api = new TmdbApi(KEY);
        TmdbMovieFetcher fetcher = new TmdbMovieFetcher(api);
        TmdbMovieConverter converter = new TmdbMovieConverter();

        MovieDiscoveryPersistence movieDiscoveryPersistence = new TmdbMovieDiscoveryPersistence(fetcher, converter);
        homeDiscoveryService = new HomeDiscoveryService(movieDiscoveryPersistence);
    }

    @Test
    public void getPopularMovies_invalidPage_shouldThrowError(){
        assertThrows(IllegalArgumentException.class, () -> homeDiscoveryService.getPopularMovies(-1, 1));
    }

    @Test
    public void getPopularMovies_invalidLimit_shouldThrowError(){
        assertThrows(IllegalArgumentException.class, () -> homeDiscoveryService.getPopularMovies(1, -1));
    }

    @Test
    public void getUpcomingMovies_invalidPage_shouldThrowError(){
        assertThrows(IllegalArgumentException.class, () -> homeDiscoveryService.getUpcomingMovies(-1, 1));
    }

    @Test
    public void getUpcomingMovies_invalidLimit_shouldThrowError(){
        assertThrows(IllegalArgumentException.class, () -> homeDiscoveryService.getUpcomingMovies(1, -1));
    }

    @Test
    public void getNowPlayingMovies_invalidPage_shouldThrowError(){
        assertThrows(IllegalArgumentException.class, () -> homeDiscoveryService.getNowPlayingMovies(-1, 1));
    }

    @Test
    public void getNowPlayingMovies_invalidLimit_shouldThrowError(){
        assertThrows(IllegalArgumentException.class, () -> homeDiscoveryService.getNowPlayingMovies(1, -1));
    }

    @Test
    public void getPopularMovies_validInput_shouldWork(){
        int limit = 1;
        List<MoviePreview> movies = homeDiscoveryService.getPopularMovies(1, limit);
        assertNotNull(movies);
        assertTrue(movies.size() <= limit); //Ensure the size is not greater than the limit
    }

    @Test
    public void getUpcomingMovies_validInput_shouldWork(){
        int limit = 2;
        List<MoviePreview> movies = homeDiscoveryService.getUpcomingMovies(2, limit);
        assertNotNull(movies);
        assertTrue(movies.size() <= limit); //Ensure the size is not greater than the limit
    }

    @Test
    public void getNowPlayingMovies_validInput_shouldWork(){
        int limit = 3;
        List<MoviePreview> movies = homeDiscoveryService.getNowPlayingMovies(3, limit);
        assertNotNull(movies);
        assertTrue(movies.size() <= limit); //Ensure the size is not greater than the limit
    }
}