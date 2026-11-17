package com.example.sceneit.business.domain.entities.unit_tests;

import static org.junit.Assert.assertEquals;

import com.example.sceneit.business.domain.entities.Director;

import org.junit.Test;

public class DirectorTest {
    @Test
    public void constructor_shouldAcceptValidInput(){
        Director director = new Director(1, "name");
        assertEquals(1, director.getDirectorId());
        assertEquals("name", director.getDirectorName());
    }
}
