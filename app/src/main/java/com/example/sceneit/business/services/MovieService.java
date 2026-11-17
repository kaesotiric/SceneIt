package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.business.services.search.MovieRetrievalServiceException;
import com.example.sceneit.business.services.search.MovieRetrievalServiceException.Field;
import com.example.sceneit.persistence.interfaces.MoviePersistence;

import java.util.List;
import java.util.Objects;

/* Handles the business logic */

// TODO: select home page movies
// TODO: NEEDS TO BE REFACTORED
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
        } catch (MovieRetrievalServiceException e) {
            throw new MovieRetrievalServiceException(Field.MOVIE_DETAILS, "Unable to load movie details");
        }
    }

    public List<MovieTag> getGenreByMovieId(long movieId) {
        try {
            return moviePersistence.getGenreByMovieId(movieId);
        } catch (MovieRetrievalServiceException e) {
            throw new MovieRetrievalServiceException(Field.GENRES, "Unable to load movie genres");
        }
    }


        public List<Director> getDirectorsByMovieId(long movieId) {
            try{
            return moviePersistence.getDirectorsByMovieId(movieId);
            } catch (MovieRetrievalServiceException e) {
                throw new MovieRetrievalServiceException(Field.DIRECTORS, "Unable to load movie directors");
            }
        }

        public List<Actor> getActorsByMovieId(long movieId) {
            try {
            return moviePersistence.getActorsByMovieId(movieId);
            } catch (MovieRetrievalServiceException e) {
                throw new MovieRetrievalServiceException(Field.CAST, "Unable to load movie actors");
            }
        }

}
