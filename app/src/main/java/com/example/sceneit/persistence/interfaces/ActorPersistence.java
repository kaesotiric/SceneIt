package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Actor;

import java.util.List;
import java.util.Map;

public interface ActorPersistence {
    List<Actor> getAllActors();
    Map<Long, List<Actor>> getActorsFromMovie(List<Long> movieId);
}
