package com.example.sceneit.domain;

public class Actor {

    private final long id;
    private final String name;
    private final String knownFor;

    public Actor(long id, String name, String knownFor){
        this.id = id;
        this.name = name;
        this.knownFor = knownFor;
        this.validateInvariants();
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    private void validateInvariants(){
        if(id < 1)
            throw new IllegalArgumentException("Cast's id must be greater than or equal to 1, but is " + id);
        if(name == null || name.isEmpty())
            throw new IllegalArgumentException("Cast's name must not be empty, but is empty");
    }

}
