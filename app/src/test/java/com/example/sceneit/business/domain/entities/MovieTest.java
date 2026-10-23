package com.example.sceneit.business.domain.entities;

import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

import com.example.sceneit.business.domain.entities.Movie;

public class MovieTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Movie movie = new Movie(1, "title", 1, Duration.ofHours(1), "plotSummary");
        assertEquals(1, movie.getMovieId());
        assertEquals("title", movie.getTitle());
        assertEquals(1, movie.getDirectorId());
        assertEquals(Duration.ofHours(1), movie.getPlannedDuration());
        assertEquals("plotSummary", movie.getPlotSummary());
    }

}
