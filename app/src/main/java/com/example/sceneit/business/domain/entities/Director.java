package com.example.sceneit.business.domain.entities;

public class Director {
    private long directorId;
    private String name;

    public Director(long directorId, String name) {
        this.directorId = directorId;
        this.name = name;
    }

    public long getDirectorId() {
        return directorId;
    }

    public String getDirectorName() {
        return name;
    }
}
