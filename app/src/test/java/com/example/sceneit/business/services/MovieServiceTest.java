package com.example.sceneit.business.services;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.Movie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.persistence.ActorPersistenceStub;
import com.example.sceneit.persistence.DirectorPersistenceStub;
import com.example.sceneit.persistence.MoviePersistenceStub;
import com.example.sceneit.persistence.TagPersistenceStub;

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

        // Initialize MovieService with its dependencies
        movieService = new MovieService(movieDB, tagDB, actorDB, directorDB);
    }
    @Test
    public void getAllMoviesTest() {
        // Tests whether MovieService retrieves all movies from persistence
        // Stub currently has 4 movies
        List<Movie> movies = movieService.getAllMovies();

        assertNotNull(movies);
        assertEquals(4, movies.size());

        // Tracks whether each expected movie exists in the returned list.
        boolean hasInterstellar = false;
        boolean hasInception = false;
        boolean hasTitanic = false;
        boolean hasBarbie = false;

        // was
        for (Movie movie : movies) {
            if (movie.getTitle().equals("Interstellar")) {
                hasInterstellar = true;
            }
            if (movie.getTitle().equals("Inception")) {
                hasInception = true;
            }
            if (movie.getTitle().equals("Titanic")) {
                hasTitanic = true;
            }
            if (movie.getTitle().equals("Barbie")) {
                hasBarbie = true;
            }
        }
        // Changed it up because the initial test assumes a specific order and that is gonna be an issue for querying later
        assertTrue(hasInterstellar);
        assertTrue(hasInception);
        assertTrue(hasTitanic);
        assertTrue(hasBarbie);
    }

    @Test
    public void getMovieByIdTest() {
        // Retrieves the movie with ID 1
        Movie movie = movieService.getMovieById(1L);

        assertNotNull(movie);
        assertEquals(1L, movie.getMovieId());
        assertEquals("Interstellar", movie.getTitle());
    }

    @Test
    public void getMovieByIdNotFoundTest() {
        // Checks that an invalid movie ID returns null
        Movie movie = movieService.getMovieById(999999L);

        assertNull(movie);
    }

    @Test
    public void getMoviesByDirectorIdTest() {
        // Checks that Christopher Nolan directed Interstellar and Inception
        List<Movie> movies = movieService.getMoviesByDirectorId(1L);

        assertNotNull(movies);
        assertEquals(2, movies.size());

        boolean hasInterstellar = false;
        boolean hasInception = false;

        for (Movie movie: movies) {
            if (movie.getMovieId() == 1L) {
                hasInterstellar = true;
            }
            if (movie.getMovieId() == 2L) {
                hasInception = true;
            }
        }

        assertTrue(hasInterstellar);
        assertTrue(hasInception);
    }

    @Test
    public void getMoviesByDirectorIdNotFoundTest() {

        List<Movie> movies = movieService.getMoviesByDirectorId(99L);// Checks that an invalid director ID returns an empty list

        assertNotNull(movies);
        assertTrue(movies.isEmpty());
    }

    @Test
    public void getGenreByMovieIdTest() {
        // Checks that Interstellar has Sci-Fi and Adventure genres
        List<MovieTag> genres = movieService.getGenreByMovieId(1L);

        assertNotNull(genres);
        assertEquals(2, genres.size());

        boolean hasSciFi = false;
        boolean hasAdventure = false;

        for (MovieTag genre: genres) {
            if (genre.getGenre().equals("Sci-Fi")) {
                hasSciFi = true;
            }
            if (genre.getGenre().equals("Adventure")) {
                hasAdventure = true;
            }
        }

        assertTrue(hasSciFi);
        assertTrue(hasAdventure);
    }
    @Test
    public void getGenreByMovieIdNotFoundTest() {
        // Checks if invalid movie ID returns no genres
        List<MovieTag> genres = movieService.getGenreByMovieId(99999L);

        assertNotNull(genres);
        assertTrue(genres.isEmpty());
    }

    @Test
    public void getDirectorsByMovieIdTest() {
        // Interstellar directed by Christopher Nolan
        List<Director> directors = movieService.getDirectorsByMovieId(1L);

        assertNotNull(directors);
        assertEquals(1, directors.size());
        assertEquals(1L, directors.get(0).getDirectorId());
    }

    @Test
    public void getDirectorsByMovieIdNotFoundTest() {
        // Checks that an invalid movie ID returns no directors
        List<Director> directors = movieService.getDirectorsByMovieId(9999L);

        assertNotNull(directors);
        assertTrue(directors.isEmpty());
    }

    @Test
    public void getActorsByMovieIdTest() {
        // Checks that Interstellar has the correct actors
        List<Actor> actors = movieService.getActorsByMovieId(1L);

        assertNotNull(actors);
        assertEquals(3, actors.size());

        boolean hasMatthew = false;
        boolean hasAnne = false;
        boolean hasJessica = false;

        for (Actor actor : actors) {
            if (actor.getName().equals("Matthew McConaughey")) {
                hasMatthew = true;
            }
            if (actor.getName().equals("Anne Hathaway")) {
                hasAnne = true;
            }
            if (actor.getName().equals("Jessica Chastain")) {
                hasJessica = true;
            }
        }

        assertTrue(hasMatthew);
        assertTrue(hasAnne);
        assertTrue(hasJessica);
    }

    @Test
    public void getActorsByMovieIdNotFoundTest() {
        // Checks that an invalid movie ID returns no actors
        List<Actor> actors = movieService.getActorsByMovieId(99L);

        assertNotNull(actors);
        assertTrue(actors.isEmpty());
    }
}
