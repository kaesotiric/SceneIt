package com.example.sceneit.business.services.unit_tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import com.example.sceneit.business.services.FilterService;
import com.example.sceneit.persistence.stubs.ActorPersistenceStub;
import com.example.sceneit.persistence.stubs.DirectorPersistenceStub;
import com.example.sceneit.persistence.stubs.MoviePersistenceStub;
import com.example.sceneit.persistence.stubs.TagPersistenceStub;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;
import com.example.sceneit.persistence.tmdbAPI.TmdbMoviePersistence;

import org.junit.Before;

//TODO: REFACTOR
public class FilterServiceTest {
        private FilterService filterService;

        @Before
        public void setUp() {
            //Mock these, since we only care about the filter services in this unit test
            TagPersistence tagDB = mock(TagPersistenceStub.class);
            ActorPersistence actorDB = mock(ActorPersistenceStub.class);
            DirectorPersistence directorDB = mock(DirectorPersistenceStub.class);
            MoviePersistence movieDB = mock(TmdbMoviePersistence.class);

            filterService = new FilterService(movieDB); // Injects persistence through its interface
        }

    }

