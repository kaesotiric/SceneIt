package com.example.sceneit.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.sceneit.business.domain.entities.Movie;
import com.example.sceneit.persistence.stubs.ActorPersistenceStub;
import com.example.sceneit.persistence.stubs.DirectorPersistenceStub;
import com.example.sceneit.persistence.stubs.MoviePersistenceStub;
import com.example.sceneit.persistence.stubs.TagPersistenceStub;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class FilterServiceTest {
        private FilterService filterService;

        @Before
        public void setUp() {
            // Initializes fresh persistence dependencies before every test
            TagPersistence tagDB = new TagPersistenceStub();
            ActorPersistence actorDB = new ActorPersistenceStub();
            DirectorPersistence directorDB = new DirectorPersistenceStub();
            MoviePersistence movieDB = new MoviePersistenceStub(tagDB, actorDB, directorDB);

            filterService = new FilterService(movieDB); // Injects persistence through its interface
        }

        @Test
        public void filterByActorTest() {
            // Checks that Leonardo DiCaprios movies are retrieved
            List<Movie> movies = filterService.filterByActor("Leonardo DiCaprio");

            assertNotNull(movies);
            assertEquals(2, movies.size());
            assertTrue(containsMovie(movies, 2L)); // Inception
            assertTrue(containsMovie(movies, 3L)); // Titanic
        }

        @Test
        public void filterByActorNotFoundTest() {
            // Checks that an unknown actor returns empty list
            List<Movie> movies = filterService.filterByActor("Unknown Actor");

            assertNotNull(movies);
            assertTrue(movies.isEmpty());
        }

        @Test
        public void filterByActorCaseInsensitiveTest() {
            // Checks that actor searches are case insensitive
            List<Movie> movies = filterService.filterByActor("leonardo dicaprio");

            assertNotNull(movies);
            assertEquals(2, movies.size());
            assertTrue(containsMovie(movies, 2L)); // Inception
            assertTrue(containsMovie(movies, 3L)); // Titanic
        }

        @Test
        public void filterByGenreTest() {
            // Checks that Sci-Fi returns Interstellar and Inception
            List<Movie> movies = filterService.filterByGenre("Sci-Fi");

            assertNotNull(movies);
            assertEquals(2, movies.size());
            assertTrue(containsMovie(movies, 1L)); // Interstellar
            assertTrue(containsMovie(movies, 2L)); // Inception
        }

        @Test
        public void filterByGenreNotFoundTest() {
            // Checks that an unknown genre returns empty list
            List<Movie> movies = filterService.filterByGenre("Unknown Genre");

            assertNotNull(movies);
            assertTrue(movies.isEmpty());
        }

        @Test
        public void filterByGenreCaseInsensitiveTest() {
            // Checks if genre searches are case insensitive
            List<Movie> movies = filterService.filterByGenre("sci-fi");

            assertNotNull(movies);
            assertEquals(2, movies.size());
            assertTrue(containsMovie(movies, 1L)); // Interstellar
            assertTrue(containsMovie(movies, 2L)); // Inception
        }

        // Checks whether the returned movies contain the specified movie ID
        private boolean containsMovie(List<Movie> movies, long movieId) {
            boolean found = false;

            for (Movie movie : movies) {
                if (movie.getMovieId() == movieId) {
                    found = true;
                }
            }
            return found;
        }
    }

