package com.example.sceneit.business.domain.entities;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MoviePreviewTest {

    private final MoviePreview preview = new MoviePreview(1L, "Movie", "Description", "URL", 1.0);

    @Test
    public void constructor_shouldAcceptValid()
    {
        assertEquals(1L, preview.getMovieId());
        assertEquals("Movie", preview.getTitle());
        assertEquals("Description", preview.getOverview());
        assertEquals("URL", preview.getPosterUrl());
        assertEquals((Double)1.0, preview.getRating());
    }
}
