package com.example.sceneit.application;

import com.example.sceneit.domain.entities.Movie;
import com.example.sceneit.persistence.MoviePersistenceStub;

import java.util.List;

public class MovieService {
    private final MoviePersistenceStub movieDB;

    public MovieService(MoviePersistenceStub movieDB){
        this.movieDB = movieDB;
    }
    // Returns all the movies from our fake db
    public List<Movie> getAllMovies(){
        return movieDB.getAllMovies();
    }


}
