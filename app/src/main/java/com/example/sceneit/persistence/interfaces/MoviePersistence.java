package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.domain.entities.Movie;

import java.util.ArrayList;
import java.util.List;

public interface MoviePersistence {

    List<Movie> getAllMovies();

    Movie getMovieByID(long movieId);

    List<Movie> getByGenres(String genre);

    List<Movie> getActorsByMovie(String actorName);
    List<Movie> getByDirector(long directorId);
}
