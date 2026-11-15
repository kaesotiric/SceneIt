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

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class
SceneItMovieServiceTest
{

    private MovieService movieService;
    private MoviePersistence movieDB;

    @Before
    public void setup()
    {
        //Required for creating our real DB
        Context context = getApplicationContext();

        movieDB = new MoviePersistenceReal(context); //TODO: Need actual methods first

        //We don't actually care about testing these components in this test
        //So, we can mock them instead!
        TagPersistence tagDB = mock(TagPersistence.class);
        ActorPersistence actorDB = mock(ActorPersistence.class);
        DirectorPersistence directorDB = mock(DirectorPersistence.class);

        movieService = new MovieService(movieDB, tagDB, actorDB, directorDB);
    }

    @Test
    public void getMovieById_shouldReturnMatchingMovie()
    {
        // Retrieves the movie with ID 1
        SceneItMovie sceneItMovie = movieService.getMovieById(1L);

        assertNotNull(sceneItMovie);
        assertEquals(1L, sceneItMovie.getMovieId());
        assertEquals("Interstellar", sceneItMovie.getTitle());
    }
}
