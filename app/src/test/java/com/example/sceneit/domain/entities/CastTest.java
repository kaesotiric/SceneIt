package com.example.sceneit.domain.entities;

import org.junit.Test;

import static org.junit.Assert.*;

public class CastTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Cast cast = new Cast(1, "name");
        assertEquals(1, cast.getId());
        assertEquals("name", cast.getName());
    }

}
