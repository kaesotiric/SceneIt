package com.example.sceneit.business.domain.entities;

public class Actor {

    private final long id;
    private final String name;
    private final String knownFor;

    public Actor(long id, String name, String knownFor){
        this.id = id;
        this.name = name;
        this.knownFor = knownFor;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

}
