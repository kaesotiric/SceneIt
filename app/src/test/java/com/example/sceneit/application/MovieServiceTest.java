package com.example.sceneit.application;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.example.sceneit.domain.entities.Movie;
import com.example.sceneit.persistence.ActorPersistenceStub;
import com.example.sceneit.persistence.DirectorPersistenceStub;
import com.example.sceneit.persistence.MoviePersistenceStub;
import com.example.sceneit.persistence.TagPersistenceStub;
import com.example.sceneit.persistence.interfaces.MoviePersistence;

import java.util.List;


public class MovieServiceTest {
    private MovieService movieService;
    private MoviePersistenceStub movieDB;

    @Before
    public void setUp() { // Initialize MovieDB dependencies so we don't have to keep rewriting it in each test later
        TagPersistenceStub tagDB = new TagPersistenceStub();
        ActorPersistenceStub actorDB = new ActorPersistenceStub();
        DirectorPersistenceStub directorDB = new DirectorPersistenceStub();
        movieDB = new MoviePersistenceStub(tagDB, actorDB, directorDB);

        // Initialize MovieService
        movieService = new MovieService(movieDB);
    }
    @Test
    public void getAllMoviesTest() {

        List<Movie> movies = movieService.getAllMovies();

        assertNotNull(movies);
        assertEquals(4, movies.size());
        assertEquals("Interstellar", movies.get(0).getTitle());
        assertEquals("Inception", movies.get(1).getTitle());
        assertEquals("Titanic", movies.get(2).getTitle());
        assertEquals("Barbie", movies.get(3).getTitle());
    }
}
