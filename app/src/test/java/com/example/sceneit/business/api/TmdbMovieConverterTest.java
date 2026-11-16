package com.example.sceneit.business.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;

import org.junit.Before;
import org.junit.Test;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;

public class TmdbMovieConverterTest
{
    private static final String POSTER_BASE_URL =  "https://image.tmdb.org/t/p/w500";

    private TmdbMovieConverter converter;
    private TmdbMovieFetcher fetcher;
    private final TmdbApi api = new TmdbApi("eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJlMzdmZTk5YmE0YmVlYWY0NDY0NjNhMTMyYjIzYzQwNSIsIm5iZiI6MTc5MzgwNTgwMi4yNDQsInN1YiI6IjZhZWI0ZGVhMWEwYjI3ZWEzOWFhM2EzMyIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.14P1MkxmyI4vZ89_xo7LOsDKMZotyZ59Uncwgp2IgRM");

    @Before
    public void setup()
    {
        fetcher = new TmdbMovieFetcher(api);
        converter = new TmdbMovieConverter();
    }

    @Test
    public void convertToMoviePrev_shouldReturnCorrect()
    {
        try
        {
            MovieDb testMovie = fetcher.fetchMovieById(550); //Get the movie

            SceneItMovie movie = converter.convertToMovie(testMovie, 1); //Not the correct director ID, but we don't care for this test
            assertNotNull(movie);
            assertEquals("Fight Club", movie.getTitle());
        }
        catch(TmdbException e)
        {
            System.err.println();
        }
    }

    @Test
    public void convertToMoviePrev_shouldThrowError_nullPointer()
    {
        long id = -1; //No movie -> null object -> Object.requireNotNull() throws error
    }

    @Test
    public void convertToMovie_shouldReturnCorrect()
    {
        long id = 550;
    }

    @Test
    public void convertToMovie_shouldThrowError_NAMEOFERROR()
    {
        long id = -1;
    }

    @Test
    public void convertToDirectors_shouldReturnCorrect()
    {
        long id = 550;
    }

    @Test
    public void convertToDirectors_shouldThrowError_NAMEOFERROR()
    {
        long id = -1;
    }

    @Test
    public void convertToMovieTags_shouldReturnCorrect()
    {
        long id = 550;
    }

    @Test
    public void convertToMovieTags_shouldThrowError_NAMEOFERROR()
    {
        long id = -1;
    }

    @Test
    public void convertToActors_shouldReturnCorrect()
    {
        long id = 550;
    }

    @Test
    public void convertToActors_shouldThrowError_NAMEOFERROR()
    {
        long id = -1;
    }
}
