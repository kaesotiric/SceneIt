package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.mockito.Mockito.mock;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.sceneit.business.services.FilterService;
import com.example.sceneit.persistence.MoviePersistenceReal;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;
import com.example.sceneit.persistence.stubs.ActorPersistenceStub;
import com.example.sceneit.persistence.stubs.DirectorPersistenceStub;
import com.example.sceneit.persistence.stubs.MoviePersistenceStub;
import com.example.sceneit.persistence.stubs.TagPersistenceStub;

import org.junit.Before;
import org.junit.runner.RunWith;


@RunWith(AndroidJUnit4.class)
public class FilterServiceTest
{
    private FilterService filterService;

    @Before
    public void setup()
    {
        Context context = getApplicationContext();

        // Initializes fresh persistence dependencies before every test
        //Mock the DBs we are not testing directly
        TagPersistence tagDB = mock(TagPersistence.class);
        ActorPersistence actorDB = mock(ActorPersistence.class);
        DirectorPersistence directorDB = mock(DirectorPersistence.class);
        MoviePersistence movieDB = new MoviePersistenceReal(context);

        filterService = new FilterService(movieDB); // Injects persistence through its interface
    }
}
