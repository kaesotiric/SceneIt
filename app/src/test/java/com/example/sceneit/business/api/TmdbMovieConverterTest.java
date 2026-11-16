package com.example.sceneit.business.api;

import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;

import org.junit.Before;
import org.junit.Test;

public class TmdbMovieConverterTest
{
    private static final String POSTER_BASE_URL =  "https://image.tmdb.org/t/p/w500";

    private TmdbMovieConverter converter;
    @Before
    public void setup()
    {
        converter = new TmdbMovieConverter();
    }

    @Test
    public void convertToMoviePrev_shouldReturnCorrect()
    {
        long id = 550; //Should be the preview for the movie Fight Club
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
