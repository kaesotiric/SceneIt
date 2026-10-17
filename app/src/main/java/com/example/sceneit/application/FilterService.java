package com.example.sceneit.application;

import com.example.sceneit.persistence.MoviePersistenceStub;

public class FilterService {
    public MoviePersistenceStub moviePersistenceStub;

    public FilterService(MoviePersistenceStub moviePersistenceStub) {
        this.moviePersistenceStub = moviePersistenceStub;
    }

//    public ArrayList<Movie> filterByActor(String actor) {
//        return moviePersistenceStub.getActorsByMovie(actor);
//    }
//
//    public ArrayList<Movie> filterByGenre(String tag) {
//        return moviePersistenceStub.getByGenres(tag);
//    }

    // @@ Methods needed for persistence
//    public ArrayList<Movie> filterByRating(float rating){
//        return moviePersistenceStub.getByRating(rating);
//    }
//
//    public ArrayList<Movie> filterByYear(int year){
//        return moviePersistenceStub.getByYear(year);
//    }

}