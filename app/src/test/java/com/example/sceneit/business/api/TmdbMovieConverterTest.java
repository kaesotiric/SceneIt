package com.example.sceneit.business.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.mock;

import com.example.sceneit.BuildConfig;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.persistence.tmdbAPI.InvalidDirectorException;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieConverter;
import com.example.sceneit.persistence.tmdbAPI.TmdbMovieFetcher;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;

import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.model.core.Movie;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;

//Note: I used this lookup site to get the IDs for tests https://davecollections.github.io/tmdb-id-lookup/

public class TmdbMovieConverterTest
{
    private TmdbMovieFetcher fetcher;
    private TmdbMovieConverter converter;

    @BeforeClass
    public static void removeConscryptProvider() {
        java.security.Security.removeProvider("Conscrypt");
    }


    @Before
    public void setup() {
        TmdbApi api = new TmdbApi(BuildConfig.TMDB_READ_TOKEN);
        fetcher = new TmdbMovieFetcher(api); // Needed to get TMDB movies to our SceneIt Movies
        converter = new TmdbMovieConverter();
    }

    @Test
    public void convertToMovie_shouldReturnCorrectInfo() throws TmdbException {
            MovieDb testMovie = fetcher.fetchMovieById(550); //Get the movie. 550 is Fight Club
            SceneItMovie movie = converter.convertToMovie(testMovie, 1); //Not the correct director ID, but we don't care for this test
            assertNotNull(movie);
            assertEquals("Fight Club", movie.getTitle());
            assertEquals(550, movie.getMovieId());
    }

    // Removed fetching an invalid movie because that would immediately throw a tmdb exception and thats not what were checking
    @Test
    public void convertToMovie_shouldThrowError_nullPointerException(){
            assertThrows(NullPointerException.class, () -> converter.convertToMovie(null, 1L));
    }


    @Test
    public void convertToMovie_invalidDirector_shouldThrowError_nullPointerException() {
        MovieDb testMovie = mock(MovieDb.class);
        assertThrows(InvalidDirectorException.class, () -> converter.convertToMovie(testMovie, -1L));
    }

    @Test
    public void convertToMoviePrev_shouldReturnCorrectInfo() throws TmdbException {
            List<Movie> testMovies = fetcher.fetchNowPlayingMovies(1);
            List<MoviePreview> movies = converter.convertToMoviePreviews(testMovies);
            assertNotNull(movies);
            assertEquals(testMovies.size(), movies.size());

            String movieTitle1 = testMovies.get(0).getTitle();
            assertEquals(movieTitle1, movies.get(0).getTitle());

    }

    @Test
    public void convertToMoviePrev_shouldThrowError_nullPointerException() {
            assertThrows(NullPointerException.class, () -> converter.convertToMoviePrev(null));
    }

    @Test
    public void convertToDirectors_shouldReturnCorrect_forSingleDirector() throws TmdbException {
            // 550 is Fight Club, directed by the great David Fincher
            MovieDb testMovie = fetcher.fetchMovieById(550);
            List<Director> directors = converter.convertToDirectors(testMovie);
            assertNotNull(directors);

            // Set up our directors, then compare to the list we got
            Director director = new Director(7467, "David Fincher");
            assertEquals(directors.get(0).getDirectorName(), director.getDirectorName());
            assertEquals(directors.get(0).getDirectorId(), director.getDirectorId());

    }

    @Test
    public void convertToDirectors_shouldReturnCorrect_forMultipleDirectors() throws TmdbException {
            //603 is The Matrix
            //Which has two directors! Want to make sure that we get BOTH
            MovieDb testMovie = fetcher.fetchMovieById(603);
            List<Director> directors = converter.convertToDirectors(testMovie);
            assertNotNull(directors);

            //Set up our directors, then compare to the list we got
            Director director1 = new Director(9339, "Lilly Wachowski");
            Director director2 = new Director(9340, "Lana Wachowski");

            //Goes descending order in IDs for each element added, so keep that in mind
            assertEquals(directors.get(0).getDirectorName(), director2.getDirectorName());
            assertEquals(directors.get(0).getDirectorId(), director2.getDirectorId());
            assertEquals(directors.get(1).getDirectorName(), director1.getDirectorName());
            assertEquals(directors.get(1).getDirectorId(), director1.getDirectorId());

    }

    @Test
    public void convertToDirectors_shouldThrowError_NullPointerException() {
            assertThrows(NullPointerException.class, () -> converter.convertToDirectors(null));
    }

    @Test
    public void convertToMovieTags_shouldReturnCorrect() throws TmdbException {
            MovieDb testMovie = fetcher.fetchMovieById(550);
            List<MovieTag> movieTags = converter.convertToMovieTags(testMovie);
            assertNotNull(movieTags);

            assertEquals("Drama", movieTags.get(0).getGenre());
            assertEquals("Thriller", movieTags.get(1).getGenre());
    }

    @Test
    public void convertToMovieTags_shouldThrowError_NullPointerException(){
        assertThrows(NullPointerException.class, () -> converter.convertToMovieTags(null));
    }

    @Test
    public void convertToActors_shouldReturnCorrect() throws TmdbException {
            MovieDb testMovie = fetcher.fetchMovieById(550);
            List<Actor> actors = converter.convertToActors(testMovie);
            assertNotNull(actors);

            // Pretty safe to assume this is Fight Club if all of these 4 are in the same movie
            assertEquals("Edward Norton", actors.get(0).getName());
            assertEquals("Brad Pitt", actors.get(1).getName());
            assertEquals("Helena Bonham Carter", actors.get(2).getName());
            assertEquals("Meat Loaf", actors.get(3).getName());

    }

    @Test
    public void convertToActors_shouldThrowError_NullPointerException() {
        assertThrows(NullPointerException.class, () -> converter.convertToActors(null));
    }
}
