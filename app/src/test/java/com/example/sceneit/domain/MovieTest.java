package com.example.sceneit.domain;

import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

public class MovieTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Movie movie = new Movie(1, "title", 1,"director", Duration.ofHours(1), "plotSummary");
        assertEquals(1, movie.getMovieId());
        assertEquals("title", movie.getTitle());
        assertEquals(1, movie.getPosterId());
        assertEquals("director", movie.getDirector());
        assertEquals(Duration.ofHours(1), movie.getPlannedDuration());
        assertEquals("plotSummary", movie.getPlotSummary());
    }

    @Test
    public void constructor_shouldRejectInvalidId(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(0, "title", 1, "director", Duration.ofHours(1), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectEmptyTitle(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, null, 1, "director", Duration.ofHours(1), "plotSummary"));
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "", 1, "director", Duration.ofHours(1), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectInvalidPosterId(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", 0, "director", Duration.ofHours(1), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectEmptyDirector(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", 1, null, Duration.ofHours(1), "plotSummary"));
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", 1, "", Duration.ofHours(1), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectNullDuration(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", 1, "director", null, "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectZeroOrNegativeDuration(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", 1, "director", Duration.ofHours(-1), "plotSummary"));
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", 1, "director", Duration.ofHours(0), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectEmptyPlotSummary(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", 1, "director", Duration.ofHours(1), null));
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", 1, "director", Duration.ofHours(1), ""));
    }

}
