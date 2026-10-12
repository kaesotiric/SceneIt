package com.example.sceneit.application;

import java.util.ArrayList;

/* Movie object class which is managed by MovieManager
 */
public class Movie {

    public static final int MAX_REVIEWS = 99;
    private int id; // unique id for each movie so we can link movies to genres using their IDS on the real DB
    private String title; // title of movie
    private String director; // main director of movie for now
    private float duration;
    private ArrayList<String> castList;
    private String plotSummary;
    private ArrayList<MovieTags> genreList;
    private Review reviewList[]; //Each review on the movie so far

    public Movie(int id, String title, String director, float duration, String plotSummary, ArrayList<MovieTags>genreList,
                 ArrayList<String>castList){
        this.id = id;
        this.title = title;
        this.director = director;
        this.duration = duration;
        this.plotSummary = plotSummary;
        this.castList = castList;
        this.genreList = genreList;
        this.reviewList = new Review[MAX_REVIEWS]; //Starts null
    }

    public String getTitle() {
        return title;
    }

    public String getDirector() {
        return director;
    }

    public float getDuration() {
        return duration;
    }

    public int getId() {
        return id;
    }

    public ArrayList<String> getCastList() {
        return castList;
    }

    public String getPlotSummary() {
        return plotSummary;
    }

    public ArrayList<MovieTags> getGenreList() {
        return genreList;
    }
}

