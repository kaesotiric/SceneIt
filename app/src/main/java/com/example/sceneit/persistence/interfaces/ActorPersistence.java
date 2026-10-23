package com.example.sceneit.persistence.interfaces;

import com.example.sceneit.business.domain.entities.Actor;

import java.util.List;

public interface ActorPersistence {
    List<Actor> getAllActors();
}
