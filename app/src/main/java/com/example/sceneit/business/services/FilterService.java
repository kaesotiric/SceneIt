package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.persistence.interfaces.MoviePersistence;

import java.util.List;

// TODO: NEEDS TO BE REFACTORED
public class FilterService {
    private final MoviePersistence moviePersistence;

    public FilterService(MoviePersistence moviePersistence) {
        this.moviePersistence = moviePersistence;
    }


}