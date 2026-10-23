package com.example.sceneit.persistence;

import android.util.ArrayMap;

import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DirectorPersistenceStub implements DirectorPersistence {
    public final List<Director> directors;

    public DirectorPersistenceStub() {
        directors = new ArrayList<>();
        //hardcoded directors
        directors.add(new Director(1L, "Christopher Nolan"));
        directors.add(new Director(2L, "James Cameron"));
        directors.add(new Director(3L, "Greta Gerwig"));
    }

    @Override
    public List<Director> getAllDirectors() {
        return directors;
    }

    //hardcoded until a database is made where we can search by movieId
    @Override
    public Map<Long, List<Director>> getDirectorsFromMovie(List<Long> movieIds) {
        Map<Long, List<Director>> movieDirectorsMapped = new ArrayMap<>();
        for(long movieId: movieIds) {
            List<Director> movieDirectors = new ArrayList<>();
            movieDirectors.add(directors.get((int) movieId));
            movieDirectorsMapped.put(movieId, movieDirectors);
        }
        return movieDirectorsMapped;
    }
}
