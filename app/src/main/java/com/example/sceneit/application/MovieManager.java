package com.example.sceneit.application;

import com.example.sceneit.persistence.MoviePersistenceStub;

import java.util.ArrayList;

public class MovieManager {
    public MoviePersistenceStub movieDB;

    public MovieManager(MoviePersistenceStub movieDB){
        this.movieDB = movieDB;

    }
    // Returns all the movies from our fake db
    public ArrayList<Movie> getAllMovies(){
        return movieDB.getAllMovies();
    }

}
