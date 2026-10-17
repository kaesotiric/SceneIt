package com.example.sceneit.domain.entities;

import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

public class MovieTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Movie movie = new Movie(1, "title", "director", Duration.ofHours(1), "plotSummary");
        assertEquals(1, movie.getMovieId());
        assertEquals("title", movie.getTitle());
        assertEquals("director", movie.getDirector());
        assertEquals(Duration.ofHours(1), movie.getPlannedDuration());
        assertEquals("plotSummary", movie.getPlotSummary());
    }

}
