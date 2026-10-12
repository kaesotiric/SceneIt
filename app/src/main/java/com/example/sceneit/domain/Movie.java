package com.example.sceneit.domain;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Movie {

    private final long movieId; // unique id for each movie so we can link movies to genres using their IDS on the real DB
    private String title; // title of movie
    private String director; // main director of movie for now

    // change to duration after removing the deprecated duration field;
    private Duration plannedDuration; // turn into seconds or milliseconds when stored in data base
    private String plotSummary;

    private int posterId; // poster for the movie

    @Deprecated
    /**
     * @deprecated should use long since SQLite auto increment gives you long
     */
    private int id;

    @Deprecated
    /**
     * @deprecated float have precision issues and is hard to make contract about the unit
     */
    private float duration;

    /**
     * @deprecated violation of 1NF, should be queried by join tables instead of storing them
     */
    @Deprecated
    private List<String> castList;

    /**
     * @deprecated violation of 1NF, should be queried by join tables instead of storing them
     */
    @Deprecated
    private List<MovieTag> tagList;

    /**
     * @deprecated should not use tagList and castList to construct
     */
    @Deprecated
    public Movie(long id, String title, int posterId, String director, float duration,
                 String plotSummary, List<MovieTag> tagList, List<String> castList){
        this.movieId = id;
        this.title = Objects.requireNonNull(title);
        this.director = Objects.requireNonNull(director);
        this.duration = duration;
        this.plotSummary = Objects.requireNonNull(plotSummary);
        this.castList = new ArrayList<>();
        this.tagList = new ArrayList<>();
        this.castList.addAll(castList);
        this.tagList.addAll(tagList);
    }

    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from database.
     * @param movieId the movie's unique id, primary key
     * @param title the movie's title
     * @param director the movie's director
     * @param duration the movie's duration
     * @param plotSummary the movie's plot summary
     */
    public Movie(long movieId, String title, int posterId, String director, Duration duration, String plotSummary){
        this.movieId = movieId;
        this.title = title;
        this.posterId = posterId;
        this.director = director;
        this.plannedDuration = duration;
        this.plotSummary = plotSummary;
        this.validateInvariants();
    }

    public long getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public int getPosterId() {
        return posterId;
    }

    public String getDirector() {
        return director;
    }

    public Duration getPlannedDuration() {
        return plannedDuration;
    }

    public String getPlotSummary() {
        return plotSummary;
    }

    private void validateInvariants(){
        if(movieId < 1)
            throw new IllegalArgumentException("Movie's id must be greater or equal to 1, but is " + movieId);
        if(title == null || title.isEmpty())
            throw new IllegalArgumentException("Movie's title must not be empty, but is empty");
        if(posterId < 1)
            throw new IllegalArgumentException("Movie's poster id must be positive, but is negative");
        if(director == null || director.isEmpty())
            throw new IllegalArgumentException("Movie's director must not be empty, but is empty");
        if(plannedDuration == null)
            throw new IllegalArgumentException("Movie's duration must not be null");
        if(plannedDuration.isNegative() || plannedDuration.isZero())
            throw new IllegalArgumentException("Movie's duration must be greater than 0, but is " + plannedDuration + " seconds");
        if(plotSummary == null || plotSummary.isEmpty())
            throw new IllegalArgumentException("Movie's plot summary must not be empty, but is empty");
    }

    @Deprecated
    public int getId(){
        return id;
    }

    @Deprecated
    public float getDuration(){
        return duration;
    }

    @Deprecated
    public List<String> getCastList() {
        return Collections.unmodifiableList(castList);
    }

    @Deprecated
    public void addCast(String cast){
        this.castList.add(cast);
    }

    @Deprecated
    public boolean removeCast(String cast){
        return this.castList.remove(cast);
    }

    @Deprecated
    public void setCast(List<String> castList){
        this.castList.clear();
        this.castList.addAll(castList);
    }

    @Deprecated
    public List<MovieTag> getTagList() {
        return Collections.unmodifiableList(tagList);
    }

    @Deprecated
    public void addGenre(MovieTag movieTag){
        this.tagList.add(movieTag);
    }

    @Deprecated
    public boolean removeGenre(MovieTag movieTag){
        return this.tagList.remove(movieTag);
    }

}

