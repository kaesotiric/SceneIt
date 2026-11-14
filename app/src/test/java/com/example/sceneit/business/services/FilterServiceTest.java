package com.example.sceneit.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.sceneit.business.domain.entities.SceneItMovie;
import com.example.sceneit.persistence.stubs.ActorPersistenceStub;
import com.example.sceneit.persistence.stubs.DirectorPersistenceStub;
import com.example.sceneit.persistence.stubs.MoviePersistenceStub;
import com.example.sceneit.persistence.stubs.TagPersistenceStub;
import com.example.sceneit.persistence.interfaces.ActorPersistence;
import com.example.sceneit.persistence.interfaces.DirectorPersistence;
import com.example.sceneit.persistence.interfaces.MoviePersistence;
import com.example.sceneit.persistence.interfaces.TagPersistence;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

//TODO: REFACTOR
public class FilterServiceTest {
        private FilterService filterService;

        @Before
        public void setUp() {
            // Initializes fresh persistence dependencies before every test
            TagPersistence tagDB = new TagPersistenceStub();
            ActorPersistence actorDB = new ActorPersistenceStub();
            DirectorPersistence directorDB = new DirectorPersistenceStub();
            MoviePersistence movieDB = new MoviePersistenceStub(tagDB, actorDB, directorDB);

            filterService = new FilterService(movieDB); // Injects persistence through its interface
        }

    }

