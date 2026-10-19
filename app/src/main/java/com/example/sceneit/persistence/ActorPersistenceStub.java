package com.example.sceneit.persistence;

import android.util.ArrayMap;

import com.example.sceneit.domain.entities.Actor;
import com.example.sceneit.persistence.interfaces.ActorPersistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ActorPersistenceStub implements ActorPersistence {
    public final List<Actor> actors;

    public ActorPersistenceStub() {
        actors = new ArrayList<>();
        //hardcoded actors
        actors.add(new Actor(1, "Matthew McConaughey", "Known for Interstellar and Dallas Buyers Club"));
        actors.add(new Actor(2, "Anne Hathaway", "Known for Interstellar and The Devil Wears Prada"));
        actors.add(new Actor(3, "Jessica Chastain", "Known for Interstellar and The Martian"));
        actors.add(new Actor(4, "Leonardo DiCaprio", "Known for Inception and Titanic"));
        actors.add(new Actor(5, "Joseph Gordon-Levitt", "Known for Inception and 500 Days of Summer"));
        actors.add(new Actor(6, "Tom Hardy", "Known for Inception and Venom"));
        actors.add(new Actor(7, "Kate Winslet", "Known for Titanic"));
        actors.add(new Actor(8, "Billy Zane", "Known for Titanic"));
        actors.add(new Actor(9, "Margot Robbie", "Known for Barbie"));
        actors.add(new Actor(10, "Ryan Gosling", "Known for Barbie"));
        actors.add(new Actor(11, "America Ferrera", "Known for Barbie"));
    }

    @Override
    public List<Actor> getAllActors() {
        return actors;
    }

    //hardcoded until a database is made where we can search by movieId
    @Override
    public Map<Long, List<Actor>> getActorsFromMovie(List<Long> movieIds) {
        Map<Long, List<Actor>> casts = new ArrayMap<>();
        for(long movieId: movieIds) {
            List<Actor> cast = new ArrayList<>();
            switch ((int) movieId) {
                case 1:
                    cast.add(actors.get(0));
                    cast.add(actors.get(1));
                    cast.add(actors.get(2));
                case 2:
                    cast.add(actors.get(3));
                    cast.add(actors.get(4));
                    cast.add(actors.get(5));
                case 3:
                    cast.add(actors.get(6));
                    cast.add(actors.get(7));
                    cast.add(actors.get(8));
                case 4:
                    cast.add(actors.get(9));
                    cast.add(actors.get(10));
                    cast.add(actors.get(11));
            }
            casts.put(movieId, cast);
        }
        return casts;
    }
}
