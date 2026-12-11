package com.example.sceneit.business.services.unit_tests;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.services.movie.MovieService;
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
        movieService = new MovieService(movieDB);
    }

    @Test
    public void getMovieById_shouldReturnMatchingMovie() {
        // Retrieves the movie with ID 1
        SceneItMovie sceneItMovie = movieService.getMovieById(1300968L);

        assertNotNull(sceneItMovie);
        assertEquals(1300968L, sceneItMovie.getMovieId());
        assertEquals("Hunger Games", sceneItMovie.getTitle());
    }

    @Test
    public void getMovieById_shouldReturnNull_whenMovieNotFound() {
        // Checks that an invalid movie ID returns null
        SceneItMovie sceneItMovie = movieService.getMovieById(999999L);

        assertNull(sceneItMovie);
    }


    @Test
    public void getGenreByMovieId_shouldReturnAssociatedGenres() {
        // Checks that Interstellar has Sci-Fi and Adventure genres
        List<MovieTag> genres = movieService.getGenreByMovieId(1300968L);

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
        List<Director> directors = movieService.getDirectorsByMovieId(1300968L);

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
    public void getActorsByMovieId_shouldReturnEmptyList_whenMovieNotFound() {
        // Checks that an invalid movie ID returns no actors
        List<Actor> actors = movieService.getActorsByMovieId(99L);
        assertNotNull(actors);
        assertTrue(actors.isEmpty());
    }



    // Checks whether a genre exists in the returned list
    private boolean containsGenre(List<MovieTag> genres, String genreName) {
        boolean found = false;

        for (MovieTag genre : genres) {
            if (genre.getGenre().equals(genreName)) {
                found = true;
                break;
            }
        }
        return found;
    }
}
