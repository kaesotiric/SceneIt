package com.example.sceneit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.example.sceneit.application.MovieManager;
import com.example.sceneit.persistence.MoviePersistenceStub;

import org.junit.Before;
import org.junit.Test;

public class MovieManagerTest
{
    private MovieManager manager;

    @Before
    public void setup()
    {
        manager = new MovieManager(new MoviePersistenceStub());
    }

    //More tests to come once we get movie manager going
    //I will create exception classes too
    //Ideas to test:
    //Movie was added properly
    //Movie exists
    //Movie is not already added
}
