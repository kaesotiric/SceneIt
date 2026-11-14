package com.example.sceneit.persistence.tmdbAPI;
import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.MoviePreview;
import com.example.sceneit.business.domain.entities.MovieTag;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import uk.co.conoregan.themoviedbapi.model.core.Movie;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;

/*This class will take the tmdb objects and then convert it to usable Movie class objects */
public class TmdbMovieConverter {
    private static final String POSTER_BASE_URL =  "https://image.tmdb.org/t/p/w500";


    // Converts a tmdb movie to our own movie object
    public MoviePreview convertToMoviePrev(Movie tmdbMovie) {
        Objects.requireNonNull(tmdbMovie);

        String posterPath = tmdbMovie.getPosterPath(); // Gets the poster path from TMDB
        String posterUrl = null; // URL for movie poster

        if (posterPath != null && !posterPath.isEmpty()) {
            posterUrl = POSTER_BASE_URL + posterPath;
        }

        // Create our own MoviePreview object
        return new MoviePreview(
                tmdbMovie.getId(),
                tmdbMovie.getTitle(),
                tmdbMovie.getOverview(),
                posterUrl,
                tmdbMovie.getVoteAverage()
        );
    }
    // Converts detailed tmdb movie info into our own SceneItMovie entity
    public SceneItMovie convertToMovie(MovieDb tmdbMovie, long directorId) {
        Objects.requireNonNull(tmdbMovie);
        Integer runtime = tmdbMovie.getRuntime();

        if (runtime == null) {
            throw new IllegalArgumentException("Movie runtime is unavailable");
        }

        return new SceneItMovie(tmdbMovie.getId(), tmdbMovie.getTitle(), directorId,
                Duration.ofMinutes(runtime), tmdbMovie.getOverview());
    }

    // Converts list of tmdb movies into movie previews
    public List<MoviePreview> convertToMoviePreviews(List<Movie> tmdbMovies) {

        Objects.requireNonNull(tmdbMovies);
        List<MoviePreview> previews = new ArrayList<>();

        for (Movie movie : tmdbMovies) {
            previews.add(convertToMoviePrev(movie));
        }

        return previews;
    }

    //TODO: Converts TMDB crew members with the Director
    public List<Director> convertToDirectors(MovieDb tmdbMovie) {
        return null;
    }

    //TODO: Converts TMDB genres into our MovieTags entities
    public List<MovieTag> convertToMovieTags(MovieDb tmdbMovie) {
        return null;
    }
    //TODO: Converts TMDB cast members into our Actor entities
    public List<Actor> convertToActors(MovieDb tmdbMovie) {
        return null;
    }
}
