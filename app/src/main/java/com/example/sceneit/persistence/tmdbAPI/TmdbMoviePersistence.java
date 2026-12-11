package com.example.sceneit.persistence.tmdbAPI;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.persistence.interfaces.MoviePersistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import uk.co.conoregan.themoviedbapi.model.core.Movie;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;

public class TmdbMoviePersistence implements MoviePersistence{
    private final TmdbMovieFetcher fetcher;
    private final TmdbMovieConverter converter;

    public TmdbMoviePersistence(TmdbMovieFetcher fetcher, TmdbMovieConverter converter) {
        this.fetcher = Objects.requireNonNull(fetcher);
        this.converter = Objects.requireNonNull(converter);
    }
    // Retrieves movie details using its ID
    @Override
    public SceneItMovie getMovieById(long movieId) {
        MovieDb tmdbMovie = getTmdbMovie(movieId);
        List<Director> directors = converter.convertToDirectors(tmdbMovie);

        if (directors == null || directors.isEmpty()) {
            throw new MovieRetrievalException("No director found for movie " + movieId);
        }

        if (tmdbMovie.getRuntime() == null) {
            throw new MovieRetrievalException("Runtime unavailable for movie " + movieId);
        }

        return converter.convertToMovie(tmdbMovie, directors.get(0).getDirectorId());
    }

    // Retrieves directors associated with a movie
    @Override
    public List<Director> getDirectorsByMovieId(long movieId) {
        return converter.convertToDirectors(getTmdbMovie(movieId));
    }

    // Retrieves genres associated with a movie
    @Override
    public List<MovieTag> getGenreByMovieId(long movieId) {
        return converter.convertToMovieTags(getTmdbMovie(movieId));
    }

    // Retrieves actors associated with a movie
    @Override
    public List<Actor> getActorsByMovieId(long movieId) {
        return converter.convertToActors(getTmdbMovie(movieId));
    }

    @Override
    public MoviePreview getRandomMovie() {
        List<Movie> movies = new ArrayList<>();
        try {
            movies.addAll(fetcher.fetchPopularMovies(1));
            movies.addAll(fetcher.fetchPopularMovies(2));
            movies.addAll(fetcher.fetchPopularMovies(3));
            movies.addAll(fetcher.fetchPopularMovies(4));
            movies.addAll(fetcher.fetchPopularMovies(5));
        } catch (TmdbException e) {
            throw new MovieRetrievalException("Couldn't get a movie from the api");
        }
        int randomPage = ThreadLocalRandom.current().nextInt(1, movies.size());
        return converter.convertToMoviePrev(movies.get(randomPage));
    }


    // Retrieves movie details from TMDB and handles retrieval errors
    private MovieDb getTmdbMovie(long movieId) {
        if (movieId <= 0 || movieId > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Invalid movie ID");
        }

        try {
            MovieDb tmdbMovie = fetcher.fetchMovieById((int) movieId);
            if (tmdbMovie == null) {
                throw new MovieRetrievalException("Movie not found: " + movieId);
            }
            return tmdbMovie;
        } catch (TmdbException e) {
            throw new MovieRetrievalException("Unable to retrieve movie " + movieId, e);
        }
    }
}
