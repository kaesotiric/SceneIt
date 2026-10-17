package com.example.sceneit.persistence;

import com.example.sceneit.domain.entities.Movie;

import java.util.ArrayList;
import java.util.List;

public interface MoviePersistence {

    List<Movie> getAllMovies();

    Movie getMovieByID(long movieId);

    ArrayList<Movie> getByGenres(String genre);

    ArrayList<Movie> getActorsByMovie(String actorName);
}
