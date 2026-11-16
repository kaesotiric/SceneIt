package com.example.sceneit.business.services.unit_tests;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.services.MovieService;
import com.example.sceneit.persistence.stubs.ActorPersistenceStub;
import com.example.sceneit.persistence.stubs.DirectorPersistenceStub;
import com.example.sceneit.persistence.stubs.MoviePersistenceStub;
import com.example.sceneit.persistence.stubs.TagPersistenceStub;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;

import java.util.List;


public class SceneItMovieServiceTest {
    private MovieService movieService;
    private MoviePersistence movieDB;

    @Before
    public void setUp() { // Initialize MovieDB dependencies so we don't have to keep rewriting it in each test later
        TagPersistence tagDB = new TagPersistenceStub();
        ActorPersistence actorDB = new ActorPersistenceStub();
        DirectorPersistence directorDB = new DirectorPersistenceStub();
        movieDB = new MoviePersistenceStub(tagDB, actorDB, directorDB);

        // Initialize MovieService with its dependencies
        movieService = new MovieService(movieDB, tagDB, actorDB, directorDB);
    }
    //TODO: REFACTOR, NO LONGER USING GET ALL MOVIES
//    @Test
//    public void getAllMovies_shouldReturnAllMovies() {
//        // Tests whether MovieService retrieves all movies from persistence
//        // Stub currently has 4 movies
//        List<SceneItMovie> sceneItMovies = movieService.getAllMovies();
//
//        assertNotNull(sceneItMovies);
//        assertEquals(4, sceneItMovies.size());
//
//        // Tracks whether each expected movie exists in the returned list.
//        boolean hasInterstellar = false;
//        boolean hasInception = false;
//        boolean hasTitanic = false;
//        boolean hasBarbie = false;
//
//        // was
//        for (SceneItMovie sceneItMovie : sceneItMovies) {
//            if (sceneItMovie.getTitle().equals("Interstellar")) {
//                hasInterstellar = true;
//            }
//            if (sceneItMovie.getTitle().equals("Inception")) {
//                hasInception = true;
//            }
//            if (sceneItMovie.getTitle().equals("Titanic")) {
//                hasTitanic = true;
//            }
//            if (sceneItMovie.getTitle().equals("Barbie")) {
//                hasBarbie = true;
//            }
//        }
//        // Changed it up because the initial test assumes a specific order and that is gonna be an issue for querying later
//        assertTrue(hasInterstellar);
//        assertTrue(hasInception);
//        assertTrue(hasTitanic);
//        assertTrue(hasBarbie);
//    }

    @Test
    public void getMovieById_shouldReturnMatchingMovie() {
        // Retrieves the movie with ID 1
        SceneItMovie sceneItMovie = movieService.getMovieById(1L);

        assertNotNull(sceneItMovie);
        assertEquals(1L, sceneItMovie.getMovieId());
        assertEquals("Interstellar", sceneItMovie.getTitle());
    }

    @Test
    public void getMovieById_shouldReturnNull_whenMovieNotFound() {
        // Checks that an invalid movie ID returns null
        SceneItMovie sceneItMovie = movieService.getMovieById(999999L);

        assertNull(sceneItMovie);
    }

//    @Test
//    public void getMoviesByDirectorId_shouldReturnMatchingMovies() {
//        // Checks that Christopher Nolan directed Interstellar and Inception
//        List<SceneItMovie> sceneItMovies = movieService.getMoviesByDirectorId(1L);
//
//        assertNotNull(sceneItMovies);
//        assertEquals(2, sceneItMovies.size());
//
//        assertTrue(containsMovie(sceneItMovies, 1L));
//        assertTrue(containsMovie(sceneItMovies, 2L));
//    }
//
//    @Test
//    public void getMoviesByDirectorId_shouldReturnEmptyList_whenDirectorNotFound() {
//
//        List<SceneItMovie> sceneItMovies = movieService.getMoviesByDirectorId(99L);// Checks that an invalid director ID returns an empty list
//
//        assertNotNull(sceneItMovies);
//        assertTrue(sceneItMovies.isEmpty());
//    }

    @Test
    public void getGenreByMovieId_shouldReturnAssociatedGenres() {
        // Checks that Interstellar has Sci-Fi and Adventure genres
        List<MovieTag> genres = movieService.getGenreByMovieId(1L);

        assertNotNull(genres);
        assertEquals(2, genres.size());

        assertTrue(containsGenre(genres, "Sci-Fi"));
        assertTrue(containsGenre(genres, "Adventure"));
    }
    @Test
    public void getGenreByMovieId_shouldReturnEmptyList_whenMovieNotFound() {
        // Checks if invalid movie ID returns no genres
        List<MovieTag> genres = movieService.getGenreByMovieId(99999L);

        assertNotNull(genres);
        assertTrue(genres.isEmpty());
    }

    @Test
    public void getDirectorsByMovieId_shouldReturnAssociatedDirector() {
        // Interstellar directed by Christopher Nolan
        List<Director> directors = movieService.getDirectorsByMovieId(1L);

        assertNotNull(directors);
        assertEquals(1, directors.size());
        assertEquals(1L, directors.get(0).getDirectorId());
    }

    @Test
    public void getDirectorsByMovieId_shouldReturnEmptyList_whenMovieNotFound() {
        // Checks that an invalid movie ID returns no directors
        List<Director> directors = movieService.getDirectorsByMovieId(9999L);

        assertNotNull(directors);
        assertTrue(directors.isEmpty());
    }

    @Test
    public void getActorsByMovieId_shouldReturnAssociatedActors() {
        // Checks that Interstellar has the correct actors
        List<Actor> actors = movieService.getActorsByMovieId(1L);

        assertNotNull(actors);
        assertEquals(3, actors.size());

        assertTrue(containsActor(actors, "Matthew McConaughey"));
        assertTrue(containsActor(actors, "Anne Hathaway"));
        assertTrue(containsActor(actors, "Jessica Chastain"));
    }

    @Test
    public void getActorsByMovieId_shouldReturnEmptyList_whenMovieNotFound() {
        // Checks that an invalid movie ID returns no actors
        List<Actor> actors = movieService.getActorsByMovieId(99L);
        assertNotNull(actors);
        assertTrue(actors.isEmpty());
    }


    //=====Helper Methods====


    // Checks whether a movie exists in the returned list
    private boolean containsMovie(List<SceneItMovie> sceneItMovies, long movieId) {
        boolean found = false;

            for (SceneItMovie sceneItMovie : sceneItMovies) {
                if (sceneItMovie.getMovieId() == movieId) {
                    found = true;
                }
            }

        return found;
    }

    // Checks whether a genre exists in the returned list
    private boolean containsGenre(List<MovieTag> genres, String genreName) {
        boolean found = false;

        for (MovieTag genre : genres) {
            if (genre.getGenre().equals(genreName)) {
                found = true;
            }
        }

        return found;
    }

    // Checks whether an actor exists in the returned list
    private boolean containsActor(List<Actor> actors, String actorName) {
        boolean found = false;

        for (Actor actor : actors) {
            if (actor.getName().equals(actorName)) {
                found = true;
            }
        }

        return found;
    }
}
