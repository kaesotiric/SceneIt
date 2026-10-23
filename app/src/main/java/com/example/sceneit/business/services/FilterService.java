package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.Movie;
import com.example.sceneit.persistence.interfaces.MoviePersistence;

import java.util.List;

// TO:DO Change name to MovieSearchService so after I2, this will search and filter
public class FilterService {
    private final MoviePersistence moviePersistence;

    public FilterService(MoviePersistence moviePersistence) {
        this.moviePersistence = moviePersistence;
    }

    public List<Movie> filterByActor(String actor) {
        return moviePersistence.getMovieByActor(actor);
    }
    // For now tag will be a keyboard input from user and will change to a selectable tag in I2
    public List<Movie> filterByGenre(String tag) {
        return moviePersistence.getByGenres(tag);
    }

    // No usage yet till I2
    public List<Movie> filterByDirector(String directorName) { // Change name later to searchByDirectorName
        return moviePersistence.getMoviesByDirectorName(directorName);
    }

}