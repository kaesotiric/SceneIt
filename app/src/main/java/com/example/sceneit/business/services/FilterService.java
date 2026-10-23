package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.Movie;
import com.example.sceneit.persistence.interfaces.MoviePersistence;

import java.util.List;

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

//    public List<Movie> filterByRating(float rating){
//        return moviePersistenceStub.getByRating(rating);
//    }

    // TO DO: After persistence for Director is created
//    public List<Movie> filterByDirector(String directorName) {
//    }

}