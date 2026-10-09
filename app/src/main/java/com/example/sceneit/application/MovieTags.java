package com.example.sceneit.application;

/* Learned from 2452 not to make genre an enum since that will make refactoring for database annoying
*/
public class MovieTags {
    private int id;
    private String genre;

    public MovieTags(int id, String genre){
        this.id = id;
        this.genre = genre;
    }
    public int getId(){
        return this.id;
    }

    public String getGenre(){
        return this.genre;
    }
}
