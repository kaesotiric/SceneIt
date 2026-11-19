package com.example.sceneit.business.domain.entities;

import org.junit.Test;

import static org.junit.Assert.*;

public class ActorTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Actor actor = new Actor(1, "name", "knownFor");
        assertEquals(1, actor.getId());
        assertEquals("name", actor.getName());
    }

}
