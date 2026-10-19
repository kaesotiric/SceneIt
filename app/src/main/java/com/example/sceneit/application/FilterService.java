package com.example.sceneit.application;

import com.example.sceneit.domain.entities.Movie;
import com.example.sceneit.persistence.MoviePersistenceStub;
import com.example.sceneit.persistence.interfaces.MoviePersistence;

import java.util.List;

public class FilterService {
    private final MoviePersistence moviePersistenceStub;

    public FilterService(MoviePersistence moviePersistenceStub) {
        this.moviePersistenceStub = moviePersistenceStub;
    }

    public List<Movie> filterByActor(String actor) {
        return moviePersistenceStub.getActorsByMovie(actor);
    }

    public List<Movie> filterByGenre(String tag) {
        return moviePersistenceStub.getByGenres(tag);
    }

//    public List<Movie> filterByRating(float rating){
//        return moviePersistenceStub.getByRating(rating);
//    }

    // TO DO: After persistence for Director is created
//    public List<Movie> filterByDirector(String directorName) {
//    }

}