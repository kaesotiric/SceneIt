package com.example.sceneit.domain.entities;

import java.time.Duration;
import java.util.Objects;

public class Movie {

    private final long movieId; // unique id for each movie so we can link movies to genres using their IDS on the real DB
    private final String title; // title of movie
    private final String director; // main director of movie for now

    // TODO: change to duration after removing the deprecated duration field;
    private final Duration plannedDuration; // turn into seconds or milliseconds when stored in data base
    private final String plotSummary;

    @Deprecated
    /**
     * @deprecated float have precision issues and is hard to make contract about the unit
     */
    private float duration;

    /**
     * @deprecated should not use tagList and castList to construct
     */
    @Deprecated
    public Movie(long id, String title, String director, float duration,
                 String plotSummary){
        this.movieId = id;
        this.title = Objects.requireNonNull(title);
        this.director = Objects.requireNonNull(director);
        this.duration = duration;
        this.plotSummary = Objects.requireNonNull(plotSummary);
        this.plannedDuration = Duration.ofHours(1); // fake data for now, this constructor is going to be removed anyway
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
    public Movie(long movieId, String title, String director, Duration duration, String plotSummary){
        this.movieId = movieId;
        this.title = title;
        this.director = director;
        this.plannedDuration = duration;
        this.plotSummary = plotSummary;
    }

    public long getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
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

    @Deprecated
    public float getDuration(){
        return duration;
    }

}

