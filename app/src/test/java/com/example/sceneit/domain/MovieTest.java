package com.example.sceneit.domain;

import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

import com.example.sceneit.domain.entities.Movie;

public class MovieTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Movie movie = new Movie(1, "title", "director", Duration.ofHours(1), "plotSummary");
        assertEquals(1, movie.getMovieId());
        assertEquals("title", movie.getTitle());
        assertEquals(1, movie.getMovieId());
        assertEquals("director", movie.getDirector());
        assertEquals(Duration.ofHours(1), movie.getPlannedDuration());
        assertEquals("plotSummary", movie.getPlotSummary());
    }

    @Test
    public void constructor_shouldRejectInvalidId(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(0, "title", "director", Duration.ofHours(1), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectEmptyTitle(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, null,  "director", Duration.ofHours(1), "plotSummary"));
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "",  "director", Duration.ofHours(1), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectInvalidPosterId(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title",  "director", Duration.ofHours(1), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectEmptyDirector(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title",  null, Duration.ofHours(1), "plotSummary"));
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title",  "", Duration.ofHours(1), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectNullDuration(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", "director", null, "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectZeroOrNegativeDuration(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title",  "director", Duration.ofHours(-1), "plotSummary"));
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title",  "director", Duration.ofHours(0), "plotSummary"));
    }

    @Test
    public void constructor_shouldRejectEmptyPlotSummary(){
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", "director", Duration.ofHours(1), null));
        assertThrows(IllegalArgumentException.class, () -> new Movie(1, "title", "director", Duration.ofHours(1), ""));
    }

}
