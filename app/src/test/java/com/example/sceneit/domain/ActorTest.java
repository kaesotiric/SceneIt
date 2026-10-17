package com.example.sceneit.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class ActorTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Actor actor = new Actor(1, "name");
        assertEquals(1, actor.getId());
        assertEquals("name", actor.getName());
    }

    @Test
    public void constructor_shouldRejectInvalidId(){
        assertThrows(IllegalArgumentException.class, () -> new Actor(0, "name"));
    }

    @Test
    public void constructor_shouldRejectEmptyName(){
        assertThrows(IllegalArgumentException.class, () -> new Actor(1, null));
        assertThrows(IllegalArgumentException.class, () -> new Actor(1, ""));
    }

}
