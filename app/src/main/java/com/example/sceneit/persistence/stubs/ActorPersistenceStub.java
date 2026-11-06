package com.example.sceneit.persistence.stubs;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.persistence.interfaces.ActorPersistence;

import java.util.ArrayList;
import java.util.List;

public class ActorPersistenceStub implements ActorPersistence {
    public final List<Actor> actors;

    public ActorPersistenceStub() {
        actors = new ArrayList<>();
        //hardcoded actors
        actors.add(new Actor(1L, "Matthew McConaughey", "Known for Interstellar and Dallas Buyers Club"));
        actors.add(new Actor(2L, "Anne Hathaway", "Known for Interstellar and The Devil Wears Prada"));
        actors.add(new Actor(3L, "Jessica Chastain", "Known for Interstellar and The Martian"));
        actors.add(new Actor(4L, "Leonardo DiCaprio", "Known for Inception and Titanic"));
        actors.add(new Actor(5L, "Joseph Gordon-Levitt", "Known for Inception and 500 Days of Summer"));
        actors.add(new Actor(6L, "Tom Hardy", "Known for Inception and Venom"));
        actors.add(new Actor(7L, "Kate Winslet", "Known for Titanic"));
        actors.add(new Actor(8L, "Billy Zane", "Known for Titanic"));
        actors.add(new Actor(9L, "Margot Robbie", "Known for Barbie"));
        actors.add(new Actor(10L, "Ryan Gosling", "Known for Barbie"));
        actors.add(new Actor(11L, "America Ferrera", "Known for Barbie"));
    }

    @Override
    public List<Actor> getAllActors() {
        return actors;
    }
}
