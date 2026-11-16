package com.example.sceneit.business.api;

import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;

import org.junit.Before;
import org.junit.Test;

import uk.co.conoregan.themoviedbapi.TmdbApi;

public class TmdbMovieFetcherTest
{
    private static final String LANGUAGE = "en-US";
    private static final String REGION = "CA";
    private final TmdbApi api = null;

    private TmdbMovieFetcher fetcher;

    @Before
    public void setup()
    {
        //api = new TmdbApi();
        fetcher = new TmdbMovieFetcher(api);
    }

    @Test
    public void fetchMovieByID_shouldReturnCorrect()
    {
        long id = 550; //Common example in the api. 550 should be Fight Club!
    }

    @Test
    public void fetchMovieByID_shouldThrowError_movieNotFound()
    {
        long id = -1; //No movie with this id -> should be an error
    }

    @Test
    public void getPopularMovies_shouldReturnCorrectList()
    {

    }

    @Test
    public void getUpcomingMovies_shouldReturnCorrectList()
    {

    }

    @Test
    public void getNowPlayingMovies_shouldReturnCorrectList()
    {

    }
}
