package com.example.sceneit.business.services.integration_tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.services.MovieService;
import com.example.sceneit.persistence.MovieRetrievalException;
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

import java.util.List;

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
        //But I have no clue how to fix otherwise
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

    @Test
    public void getGenreByMovieId_shouldReturnAssociatedGenres() {
        // Checks that Fight Club has Drama and Thriller genres
        List<MovieTag> genres = movieService.getGenreByMovieId(550L);

        assertNotNull(genres);
        assertEquals(2, genres.size());

        assertTrue(containsGenre(genres, "Thriller"));
        assertTrue(containsGenre(genres, "Drama"));
    }

    @Test
    public void getGenreByMovieId_shouldReturnErrorIfInvalid() {
        assertThrows(IllegalArgumentException.class, () -> movieService.getGenreByMovieId(-1L));
    }

    @Test
    public void getDirectorsByMovieId_shouldReturnAssociatedDirector_forOneDirector() {
        // Fight Club was directed by David Fincher
        List<Director> directors = movieService.getDirectorsByMovieId(550L);

        assertNotNull(directors);
        assertEquals(1, directors.size());

        //David Fincher's ID is 7467
        assertEquals(7467, directors.get(0).getDirectorId());
    }

    @Test
    public void getDirectorsByMovieId_shouldReturnErrorIfInvalid() {
        assertThrows(IllegalArgumentException.class, () -> movieService.getDirectorsByMovieId(-1L));
    }

    @Test
    public void getActorsByMovieId_shouldReturnAssociatedActors() {
        // Checks that Austin Powers in Goldmember (id 818) has the correct actors
        List<Actor> actors = movieService.getActorsByMovieId(818L);

        assertNotNull(actors);

        assertTrue(containsActor(actors, "Mike Myers"));
        assertTrue(containsActor(actors, "Beyoncé")); //Yes, Beyoncé is in this movie lol
        assertTrue(containsActor(actors, "Seth Green"));
    }

    @Test
    public void getActorsByMovieId_shouldReturnErrorIfInvalid() {
        assertThrows(IllegalArgumentException.class, () -> movieService.getActorsByMovieId(-1L));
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
                break;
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
                break;
            }
        }

        return found;
    }
}
