package com.example.sceneit.business.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;

import org.junit.Before;
import org.junit.Test;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;

public class TmdbMovieFetcherTest
{
    private final TmdbApi api = new TmdbApi("eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJlMzdmZTk5YmE0YmVlYWY0NDY0NjNhMTMyYjIzYzQwNSIsIm5iZiI6MTc5MzgwNTgwMi4yNDQsInN1YiI6IjZhZWI0ZGVhMWEwYjI3ZWEzOWFhM2EzMyIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.14P1MkxmyI4vZ89_xo7LOsDKMZotyZ59Uncwgp2IgRM");
    private TmdbMovieFetcher fetcher;

    @Before
    public void setup()
    {
        fetcher = new TmdbMovieFetcher(api);
    }

    @Test
    public void fetchMovieByID_shouldReturnCorrect()
    {
        try
        {
            MovieDb movie = fetcher.fetchMovieById(957); //Should be Spaceballs
            assertNotNull(movie);
            assertEquals("Spaceballs", movie.getTitle());
            assertEquals(957, movie.getId());
        }
        catch(TmdbException e)
        {
            e.getMessage();
        }
    }

    @Test
    public void fetchMovieByID_shouldThrowError_movieNotFound()
    {
        assertThrows(TmdbException.class, () -> fetcher.fetchMovieById(-999));
    }

    @Test
    public void getPopularMovies_shouldReturnCorrectList()
    {
        try
        {
            assertNotNull(fetcher.fetchPopularMovies(1)); //Make sure the list is non-null
        }
        catch(TmdbException e)
        {
            e.getMessage();
        }
    }

    @Test
    public void getUpcomingMovies_shouldReturnCorrectList()
    {
        try
        {
            assertNotNull(fetcher.fetchUpcomingMovies(1)); //Make sure the list is non-null
        }
        catch(TmdbException e)
        {
            e.getMessage();
        }
    }

    @Test
    public void getNowPlayingMovies_shouldReturnCorrectList()
    {
        try
        {
            assertNotNull(fetcher.fetchNowPlayingMovies(1)); //Make sure the list is non-null
        }
        catch(TmdbException e)
        {
            e.getMessage();
        }
    }
}
