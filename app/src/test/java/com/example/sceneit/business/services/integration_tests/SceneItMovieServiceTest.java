package com.example.sceneit.business.services.integration_tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.services.MovieService;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;
import com.example.sceneit.persistence.stubs.ActorPersistenceStub;
import com.example.sceneit.persistence.stubs.DirectorPersistenceStub;
import com.example.sceneit.persistence.stubs.TagPersistenceStub;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;
import com.example.sceneit.persistence.tmdbAPI.TmdbMoviePersistence;

import org.junit.Before;
import org.junit.Test;

import uk.co.conoregan.themoviedbapi.TmdbApi;

public class
SceneItMovieServiceTest
{
    private MovieService movieService;

    @Before
    public void setup()
    {

        //Set up our TMDB API service stuff
        //NOTE: For whatever reason BuildConfig doesn't work for this?? Using the key directly for now
        //But I have no clue how to fix otherwise dude
        String API_KEY = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJlMzdmZTk5YmE0YmVlYWY0NDY0NjNhMTMyYjIzYzQwNSIsIm5iZiI6MTc5MzgwNTgwMi4yNDQsInN1YiI6IjZhZWI0ZGVhMWEwYjI3ZWEzOWFhM2EzMyIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.14P1MkxmyI4vZ89_xo7LOsDKMZotyZ59Uncwgp2IgRM";
        TmdbMovieFetcher fetcher = new TmdbMovieFetcher(new TmdbApi(API_KEY));
        TmdbMovieConverter converter = new TmdbMovieConverter();

        //Create the DBs and movieService
        TmdbMoviePersistence movieDB = new TmdbMoviePersistence(fetcher, converter);
        TagPersistence tagDB = new TagPersistenceStub();
        ActorPersistence actorDB = new ActorPersistenceStub();
        DirectorPersistence directorDB = new DirectorPersistenceStub();
        movieService = new MovieService(movieDB, tagDB, actorDB, directorDB);
    }

    @Test
    public void getMovieById_shouldReturnMatchingMovie()
    {
        long id = 550;

        // Retrieves the movie with ID 550 - Expected to be Fight Club
        SceneItMovie sceneItMovie = movieService.getMovieById(id);

        assertNotNull(sceneItMovie);
        assertEquals(550L, sceneItMovie.getMovieId());
        assertEquals("Fight Club", sceneItMovie.getTitle());
    }
}
