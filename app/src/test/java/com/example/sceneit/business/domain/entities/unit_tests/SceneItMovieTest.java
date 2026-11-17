package com.example.sceneit.business.domain.entities.unit_tests;

import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

import com.example.sceneit.business.domain.entities.SceneItMovie;

public class SceneItMovieTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        SceneItMovie sceneItMovie = new SceneItMovie(1, "title", 1, Duration.ofHours(1), "plotSummary");
        assertEquals(1, sceneItMovie.getMovieId());
        assertEquals("title", sceneItMovie.getTitle());
        assertEquals(1, sceneItMovie.getDirectorId());
        assertEquals(Duration.ofHours(1), sceneItMovie.getDuration());
        assertEquals("plotSummary", sceneItMovie.getPlotSummary());
    }

}
