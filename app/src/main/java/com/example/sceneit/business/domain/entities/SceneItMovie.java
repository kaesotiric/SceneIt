package com.example.sceneit.business.domain.entities;

import java.time.Duration;

public class SceneItMovie {

    private final long movieId; // Unique id for each movie so we can link movies to genres using their IDS on the real DB
    private final String title; // Title of movie
    private final long directorId; // Main director of movie for now
    private final Duration duration; // Turn into seconds or milliseconds when stored in data base
    private final String plotSummary;

    private boolean hideFromDiscoveryQueue = false; //Determines whether the movie will be shown by the discovery queue. User can control this

    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from database.
     * @param movieId the movie's unique id, primary key
     * @param title the movie's title
     * @param directorId the movie's director
     * @param duration the movie's duration
     * @param plotSummary the movie's plot summary
     */
    public SceneItMovie(long movieId, String title, long directorId, Duration duration, String plotSummary){
        this.movieId = movieId;
        this.title = title;
        this.directorId = directorId;
        this.duration = duration;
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

    public Duration getDuration() {
        return duration;
    }

    public String getPlotSummary() {
        return plotSummary;
    }

    public void toggleHideFromQueue(){this.hideFromDiscoveryQueue = !hideFromDiscoveryQueue;}


}

