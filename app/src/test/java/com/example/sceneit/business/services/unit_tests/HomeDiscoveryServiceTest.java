package com.example.sceneit.business.services.unit_tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.services.movie.HomeDiscoveryService;
import com.example.sceneit.persistence.interfaces.MovieDiscoveryPersistence;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;

public class HomeDiscoveryServiceTest {

    private HomeDiscoveryService homeDiscoveryService;
    private MovieDiscoveryPersistence movieDiscoveryPersistence;
    private List<MoviePreview> testMovies;
    public static int PAGE_MAX_MOVIES = 20;

    @Before
    public void setup(){
        movieDiscoveryPersistence = mock(MovieDiscoveryPersistence.class);
        homeDiscoveryService = new HomeDiscoveryService(movieDiscoveryPersistence);
        testMovies = new ArrayList<>();
        testMovies.add(new MoviePreview(1L, "Movie", "Overview", "URL", 1.0));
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
        when(movieDiscoveryPersistence.getPopularMovies(anyInt())).thenReturn(testMovies);
        List<MoviePreview> movies = homeDiscoveryService.getPopularMovies(1, PAGE_MAX_MOVIES);

        ArgumentCaptor<Integer> pageCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(movieDiscoveryPersistence).getPopularMovies(pageCaptor.capture());
        assertEquals((Integer)1, pageCaptor.getValue());

        assertNotNull(movies);
        assertTrue(movies.size() <= PAGE_MAX_MOVIES);
    }

    @Test
    public void getUpcomingMovies_validInput_shouldWork(){
        when(movieDiscoveryPersistence.getUpcomingMovies(anyInt())).thenReturn(testMovies);
        List<MoviePreview> movies = homeDiscoveryService.getUpcomingMovies(1, PAGE_MAX_MOVIES);

        ArgumentCaptor<Integer> pageCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(movieDiscoveryPersistence).getUpcomingMovies(pageCaptor.capture());
        assertEquals((Integer)1, pageCaptor.getValue());

        assertNotNull(movies);
        assertTrue(movies.size() <= PAGE_MAX_MOVIES);
    }

    @Test
    public void getNowPlayingMovies_validInput_shouldWork(){
        when(movieDiscoveryPersistence.getNowPlayingMovies(anyInt())).thenReturn(testMovies);
        List<MoviePreview> movies = homeDiscoveryService.getNowPlayingMovies(1, PAGE_MAX_MOVIES);

        ArgumentCaptor<Integer> pageCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(movieDiscoveryPersistence).getNowPlayingMovies(pageCaptor.capture());
        assertEquals((Integer)1, pageCaptor.getValue());

        assertNotNull(movies);
        assertTrue(movies.size() <= PAGE_MAX_MOVIES);
    }
}
