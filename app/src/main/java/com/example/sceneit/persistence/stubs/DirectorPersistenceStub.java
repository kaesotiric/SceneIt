package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;

import java.util.ArrayList;
import java.util.List;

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
}
