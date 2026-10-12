package com.example.sceneit.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class MovieTagTest {

    @Test
    public void constructor_shouldAcceptValidInputs(){
        MovieTag movieTag = new MovieTag(1, "genre");
        assertEquals(1, movieTag.getId());
        assertEquals("genre", movieTag.getGenre());
    }

    @Test
    public void constructor_shouldRejectInvalidId(){
        assertThrows(IllegalArgumentException.class, () -> new MovieTag(0, "genre"));
    }

    @Test
    public void constructor_shouldRejectEmptyGenre(){
        assertThrows(IllegalArgumentException.class, () -> new MovieTag(1, null));
        assertThrows(IllegalArgumentException.class, () -> new MovieTag(1, ""));
    }

}
