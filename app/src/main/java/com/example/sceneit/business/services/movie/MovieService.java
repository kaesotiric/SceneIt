package com.example.sceneit.business.services.movie;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.services.search.MovieRetrievalServiceException;
import com.example.sceneit.business.services.search.MovieRetrievalServiceException.Field;
import com.example.sceneit.persistence.tmdbAPI.MovieRetrievalException;
import com.example.sceneit.persistence.interfaces.MoviePersistence;

import java.util.List;
import java.util.Objects;

import uk.co.conoregan.themoviedbapi.model.core.Movie;

/* Handles the business logic */

public class MovieService {
    private final MoviePersistence moviePersistence;

    /**
     * Constructs an MovieService instance.
     *
     * @param moviePersistence MoviePersistence interface dependency, must not be null
     */
    public MovieService(MoviePersistence moviePersistence) {
        this.moviePersistence = Objects.requireNonNull(moviePersistence);
    }

    public SceneItMovie getMovieById(long movieId) {
        try {
            return moviePersistence.getMovieById(movieId);
        } catch (MovieRetrievalException e) {
            throw new MovieRetrievalServiceException(Field.MOVIE_DETAILS, "Unable to load movie details", e);
        }
    }

    public List<MovieTag> getGenreByMovieId(long movieId) {
        try {
            return moviePersistence.getGenreByMovieId(movieId);
        } catch (MovieRetrievalException e) {
            throw new MovieRetrievalServiceException(Field.GENRES, "Unable to load movie genres", e);
        }
    }


    public List<Director> getDirectorsByMovieId(long movieId) {
        try {
            return moviePersistence.getDirectorsByMovieId(movieId);
        } catch (MovieRetrievalException e) {
            throw new MovieRetrievalServiceException(Field.DIRECTORS, "Unable to load movie directors", e);
        }
    }

    public List<Actor> getActorsByMovieId(long movieId) {
        try {
            return moviePersistence.getActorsByMovieId(movieId);
        } catch (MovieRetrievalException e) {
            throw new MovieRetrievalServiceException(Field.CAST, "Unable to load movie actors", e);
        }
    }

    public MoviePreview getRandomMovie() {
        try {
            return moviePersistence.getRandomMovie();
        } catch (MovieRetrievalException e) {
            throw new MovieRetrievalServiceException(Field.MOVIE_DETAILS, "Unable to load movie details", e);
        }
    }
}
