package com.example.sceneit.business.domain.entities;

import java.time.Duration;
import java.util.Objects;

public class Movie {

    private final long movieId; // Unique id for each movie so we can link movies to genres using their IDS on the real DB
    private final String title; // Title of movie
    private final long directorId; // Main director of movie for now

    // TODO: change to duration after removing the deprecated duration field;
    private final Duration plannedDuration; // Turn into seconds or milliseconds when stored in data base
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
    public Movie(long id, String title, long directorId, float duration,
                 String plotSummary){
        this.movieId = id;
        this.title = Objects.requireNonNull(title);
        this.directorId = directorId;
        this.duration = duration;
        this.plotSummary = Objects.requireNonNull(plotSummary);
        this.plannedDuration = Duration.ofHours(1); // fake data for now, this constructor is going to be removed anyway
    }

    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from database.
     * @param movieId the movie's unique id, primary key
     * @param title the movie's title
     * @param directorId the movie's director
     * @param duration the movie's duration
     * @param plotSummary the movie's plot summary
     */
    public Movie(long movieId, String title, long directorId, Duration duration, String plotSummary){
        this.movieId = movieId;
        this.title = title;
        this.directorId = directorId;
        this.plannedDuration = duration;
        this.plotSummary = plotSummary;
    }

    public long getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public long getDirectorId() {
        return directorId;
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

