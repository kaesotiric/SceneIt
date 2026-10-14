package com.example.sceneit.domain.entities;

public class Cast {

    private final long id;
    private final String name;

    public Cast(long id, String name){
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }


}
