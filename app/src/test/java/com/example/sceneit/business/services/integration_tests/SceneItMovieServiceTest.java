package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.mock;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.services.MovieService;
import com.example.sceneit.persistence.MovieListPersistenceReal;
import com.example.sceneit.persistence.MoviePersistenceReal;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;
import com.example.sceneit.persistence.tmdbAPI.TmdbMoviePersistence;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import uk.co.conoregan.themoviedbapi.TmdbApi;

public class
SceneItMovieServiceTest
{
    //TODO: Refactor so it uses the already stored key
    private static final String KEY = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJlMzdmZTk5YmE0YmVlYWY0NDY0NjNhMTMyYjIzYzQwNSIsIm5iZiI6MTc5MzgwNTgwMi4yNDQsInN1YiI6IjZhZWI0ZGVhMWEwYjI3ZWEzOWFhM2EzMyIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.14P1MkxmyI4vZ89_xo7LOsDKMZotyZ59Uncwgp2IgRM";
    private MovieService movieService;
    private TmdbMoviePersistence movieDB;

    @Before
    public void setup()
    {
        //Set up our TMDB API service stuff
        TmdbApi api = new TmdbApi(KEY);
        TmdbMovieFetcher fetcher = new TmdbMovieFetcher(api);
        TmdbMovieConverter converter = new TmdbMovieConverter();
        movieDB = new TmdbMoviePersistence(fetcher, converter);

        //TODO keep this here so you can delete it just in case you may need it elsewhere as I forgot to refactor MovieService
//        //We don't actually care about testing these components in this test
//        //So, we can mock them instead!
//        TagPersistence tagDB = mock(TagPersistence.class);
//        ActorPersistence actorDB = mock(ActorPersistence.class);
//        DirectorPersistence directorDB = mock(DirectorPersistence.class);

        movieService = new MovieService(movieDB);
    }

    @Test
    public void getMovieById_shouldReturnMatchingMovie()
    {
        // Retrieves the movie with ID 550 - Fight Club
        SceneItMovie sceneItMovie = movieService.getMovieById(550L);

        assertNotNull(sceneItMovie);
        assertEquals(550L, sceneItMovie.getMovieId());
        assertEquals("Fight Club", sceneItMovie.getTitle());
    }
}
