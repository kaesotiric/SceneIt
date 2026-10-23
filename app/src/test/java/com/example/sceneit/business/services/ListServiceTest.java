package com.example.sceneit.business.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.persistence.MovieListPersistenceStub;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class ListServiceTest {
        private ListService listService;

        @Before
        public void setUp() {
            // Initializes fresh persistence data before every test
            MovieListPersistence listDB = new MovieListPersistenceStub();
            listService = new ListService(listDB);
        }

        @Test
        public void createMainListsTest() {
            // Checks that three default lists are created for a new account
            long accountId = 999L;
            listService.createMainLists(accountId);

            List<UserList> lists = listService.getListsByAccount(accountId);

            assertNotNull(lists);
            assertEquals(3, lists.size());

            boolean hasFavourites = false;
            boolean hasWatchlist = false;
            boolean hasWatched = false;

            for (UserList list : lists) {
                assertEquals(accountId, list.getAccountId()); // Verifies ownership

                if (list.getListName().equals("Favourites")) {
                    hasFavourites = true;
                }
                if (list.getListName().equals("Watchlist")) {
                    hasWatchlist = true;
                }
                if (list.getListName().equals("Watched")) {
                    hasWatched = true;
                }
            }

            assertTrue(hasFavourites);
            assertTrue(hasWatchlist);
            assertTrue(hasWatched);
        }

        @Test
        public void createListTest() {
            // Checks that a custom list is created for the correct account
            long accountId = 999L;
            int originalSize = listService.getListsByAccount(accountId).size();

            listService.createList(accountId, "My Movies");

            List<UserList> lists = listService.getListsByAccount(accountId);

            assertNotNull(lists);
            assertEquals(originalSize + 1, lists.size());
            assertEquals("My Movies", lists.get(0).getListName());
            assertEquals(accountId, lists.get(0).getAccountId());
        }

        @Test
        public void deleteListTest() {
            // Creates a custom list and deletes it using its generated ID
            long accountId = 999L;
            listService.createList(accountId, "My Movies");

            long listId = listService.getListsByAccount(accountId).get(0).getListId();

            listService.deleteList(listId);

            assertTrue(listService.getListsByAccount(accountId).isEmpty());
        }

        @Test
        public void addMovieToListTest() {
            // Checks that a movie can be added to a newly created list
            long accountId = 999L;
            listService.createList(accountId, "My Movies");

            long listId = listService.getListsByAccount(accountId).get(0).getListId();

            listService.addMovieToList(listId, 3L);

            List<Long> movieIds = listService.getMovieIdsByList(listId);

            assertNotNull(movieIds);
            assertEquals(1, movieIds.size());
            assertTrue(movieIds.contains(3L)); // Verifies movie was added
        }

        @Test
        public void addMovieToListDuplicateTest() {
            // Checks that the same movie cannot be added twice
            long accountId = 999L;
            listService.createList(accountId, "My Movies");

            long listId = listService.getListsByAccount(accountId).get(0).getListId();

            listService.addMovieToList(listId, 1L);
            listService.addMovieToList(listId, 1L);

            List<Long> movieIds = listService.getMovieIdsByList(listId);

            assertEquals(1, movieIds.size()); // Verifies no duplicates
            assertTrue(movieIds.contains(1L));
        }

        @Test
        public void removeMovieFromListTest() {
            // Checks that a movie can be removed without deleting list
            long accountId = 999L;
            listService.createList(accountId, "My Movies");

            long listId = listService.getListsByAccount(accountId).get(0).getListId();

            listService.addMovieToList(listId, 1L);
            listService.addMovieToList(listId, 2L);
            listService.removeMovieFromList(listId, 1L);

            List<Long> movieIds = listService.getMovieIdsByList(listId);

            assertEquals(1, movieIds.size());
            assertFalse(movieIds.contains(1L)); // Verifies movie was removed
            assertTrue(movieIds.contains(2L)); // Verifies other movie remains
        }

        @Test
        public void getListsByAccountTest() {
            // Checks that lists belonging to other accounts are excluded
            listService.createList(999L, "My Movies");
            listService.createList(888L, "Other Movies");

            List<UserList> lists = listService.getListsByAccount(999L);

            assertNotNull(lists);
            assertEquals(1, lists.size());

            for (UserList list : lists) {
                assertEquals(999L, list.getAccountId());
                assertEquals("My Movies", list.getListName());
            }
        }

        @Test
        public void getMovieIdsByListTest() {
            // Checks that the correct movie IDs are retrieved
            long accountId = 999L;
            listService.createList(accountId, "My Movies");

            long listId = listService.getListsByAccount(accountId).get(0).getListId();

            listService.addMovieToList(listId, 1L);
            listService.addMovieToList(listId, 2L);

            List<Long> movieIds = listService.getMovieIdsByList(listId);

            assertNotNull(movieIds);
            assertEquals(2, movieIds.size());
            assertTrue(movieIds.contains(1L));
            assertTrue(movieIds.contains(2L));
        }

        @Test
        public void getMovieIdsByNewListTest() {
            // Checks that a newly created list contains no movies
            long accountId = 999L;
            listService.createList(accountId, "My Movies");

            long listId = listService.getListsByAccount(accountId).get(0).getListId();

            List<Long> movieIds = listService.getMovieIdsByList(listId);

            assertNotNull(movieIds);
            assertTrue(movieIds.isEmpty());
        }

        @Test
        public void deleteListRemovesMoviesTest() {
            // Checks that deleting a list also removes its movie associations
            long accountId = 999L;
            listService.createList(accountId, "My Movies");

            long listId = listService.getListsByAccount(accountId).get(0).getListId();

            listService.addMovieToList(listId, 1L);
            listService.deleteList(listId);

            assertTrue(listService.getListsByAccount(accountId).isEmpty());
            assertTrue(listService.getMovieIdsByList(listId).isEmpty());
        }

        @Test
        public void addMovieToInvalidListTest() {
            // Checks that an invalid list ID does not create a new list
            int originalSize = listService.getListsByAccount(999L).size();

            listService.addMovieToList(9999L, 1L);

            assertEquals(originalSize, listService.getListsByAccount(999L).size());
            assertTrue(listService.getMovieIdsByList(9999L).isEmpty());
        }

        @Test
        public void removeMovieNotInListTest() {
            // Checks that removing a missing movie leaves the list unchanged
            long accountId = 999L;
            listService.createList(accountId, "My Movies");

            long listId = listService.getListsByAccount(accountId).get(0).getListId();

            listService.addMovieToList(listId, 1L);
            listService.removeMovieFromList(listId, 999L);

            List<Long> movieIds = listService.getMovieIdsByList(listId);

            assertEquals(1, movieIds.size());
            assertTrue(movieIds.contains(1L));
        }

        @Test
        public void getListsByInvalidAccountTest() {
            // Checks that an account with no lists returns an empty list
            List<UserList> lists = listService.getListsByAccount(9999L);

            assertNotNull(lists);
            assertTrue(lists.isEmpty());
        }
    }
