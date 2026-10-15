package com.example.sceneit.persistence;

import com.example.sceneit.domain.Movie;

import java.util.List;

public interface MoviePersistence {

    List<Movie> getAllMovies();

    Movie getMovieByID(int MovieId);

}
