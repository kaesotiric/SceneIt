package com.example.sceneit.business.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;

import org.junit.Before;
import org.junit.Test;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;

public class TmdbMovieFetcherTest
{
    private TmdbMovieFetcher fetcher;

    @Before
    public void setup()
    {
        fetcher = new TmdbMovieFetcher(new TmdbApi(BuildConfig.TMDB_READ_TOKEN));
    }

    /* Added what I removed from @Test - convertToMovie_shouldThrowError_nullPointerException
    This'll check that fetching an invalid movie will throw a tmdb exception*/
    @Test
    public void fetchMovieById_invalidId_shouldThrowTmdbException() {
        assertThrows(TmdbException.class, () -> fetcher.fetchMovieById(-1));
    }

    @Test
    public void fetchMovieByID_shouldReturnCorrect() {
        try {
            MovieDb movie = fetcher.fetchMovieById(957); //Should be Spaceballs
            assertNotNull(movie);
            assertEquals("Spaceballs", movie.getTitle());
            assertEquals(957, movie.getId());
        }
        catch(TmdbException e) {
            e.getMessage();
        }
    }

    @Test
    public void fetchMovieByID_shouldThrowError_movieNotFound() {
        assertThrows(TmdbException.class, () -> fetcher.fetchMovieById(-999));
    }

    @Test
    public void getPopularMovies_returnsNotNull() {
        try {
            assertNotNull(fetcher.fetchPopularMovies(1)); //Make sure the list is non-null
        }
        catch(TmdbException e) {
            e.getMessage();
        }
    }

    @Test
    public void getUpcomingMovies_returnsNotNull()
    {
        try {
            assertNotNull(fetcher.fetchUpcomingMovies(1)); //Make sure the list is non-null
        }
        catch(TmdbException e) {
            e.getMessage();
        }
    }

    @Test
    public void getNowPlayingMovies_returnsNotNull()
    {
        try {
            assertNotNull(fetcher.fetchNowPlayingMovies(1)); //Make sure the list is non-null
        }
        catch(TmdbException e) {
            e.getMessage();
        }
    }
}
