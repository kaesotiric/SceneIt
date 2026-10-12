package com.example.sceneit.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class CastTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Cast cast = new Cast(1, "name");
        assertEquals(1, cast.getId());
        assertEquals("name", cast.getName());
    }

    @Test
    public void constructor_shouldRejectInvalidId(){
        assertThrows(IllegalArgumentException.class, () -> new Cast(0, "name"));
    }

    @Test
    public void constructor_shouldRejectEmptyName(){
        assertThrows(IllegalArgumentException.class, () -> new Cast(1, null));
        assertThrows(IllegalArgumentException.class, () -> new Cast(1, ""));
    }

}
