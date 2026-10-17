package com.example.sceneit.persistence;

import com.example.sceneit.domain.Actor;

import java.util.List;
import java.util.Map;

public interface ActorPersistence {
    List<Actor> getAllActors();
    Map<Long, List<Actor>> getActorsFromMovie(List<Long> movieId);
}
