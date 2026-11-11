package com.example.sceneit.business.domain.entities;

import org.junit.Test;

import static org.junit.Assert.*;


public class SceneItMovieTagTest {

    @Test
    public void constructor_shouldAcceptValidInputs(){
        MovieTag movieTag = new MovieTag(1, "genre");
        assertEquals(1, movieTag.getId());
        assertEquals("genre", movieTag.getGenre());
    }

}
