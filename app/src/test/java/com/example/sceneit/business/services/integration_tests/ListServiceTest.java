package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.MovieListPersistenceReal;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ListServiceTest
{
    private MovieListPersistence movieListPersistence;
    private ListService listService;
    private SessionManager sessionManager;

    @Before
    public void setup()
    {
        Context context = getApplicationContext();

        sessionManager = mock(SessionManager.class);
        movieListPersistence = new MovieListPersistenceReal(context); //Testing the real guy this time
        listService = new ListService(movieListPersistence, sessionManager);
    }

    // Created custom list and returns generated ID
    private long createTestList() {
        long accountId = 999L;

        listService.createCustomList("My Movies");

        List<UserList> lists = listService.getListsByAccountId(accountId);

        return lists.get(0).getListId();
    }

    @Test
    public void createMainListsTest_shouldCreateDefaultList() {
        // Checks that three default lists are created for a new account
        long accountId = 999L;
        listService.createMainLists(accountId);

        List<UserList> lists = listService.getListsByAccountId(accountId);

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
    public void createListTest_shouldCreateCustomList() {
        // Checks that a custom list is created for the correct account
        int accountId = 999;
        int originalSize = listService.getListsByAccountId(accountId).size();

        listService.createCustomList("My Movies");

        List<UserList> lists = listService.getListsByAccountId(accountId);

        assertNotNull(lists);
        assertEquals(originalSize + 1, lists.size());
        assertEquals("My Movies", lists.get(0).getListName());
        assertEquals(accountId, lists.get(0).getAccountId());
    }

    @Test
    public void deleteListTest_shouldRemoveExistingList() {
        // Creates a custom list and deletes it using its generated ID

        long listId = createTestList();

        listService.deleteCustomList(listId);

        assertTrue(listService.getListsByAccountId(999L).isEmpty());
    }

    @Test
    public void addMovieToListTest_shouldAddMovie() {
        // Checks that a movie can be added to a newly created list
        long listId = createTestList(); // DRY

        listService.addMovieToList(listId, 3L);

        List<Long> movieIds = listService.getMovieIdsByListId(listId);

        assertNotNull(movieIds);
        assertEquals(1, movieIds.size());
        assertTrue(movieIds.contains(3L)); // Verifies movie was added
    }

    @Test
    public void addMovieToList_shouldNotAddDuplicateMovies() {
        // Checks that the same movie cannot be added twice
        long listId = createTestList();

        listService.addMovieToList(listId, 1L);
        listService.addMovieToList(listId, 1L);

        List<Long> movieIds = listService.getMovieIdsByListId(listId);

        assertEquals(1, movieIds.size()); // Verifies no duplicates
        assertTrue(movieIds.contains(1L));
    }

    @Test
    public void removeMovieFromList_shouldRemoveSpecifiedMovie (){
        // Checks that a movie can be removed without deleting list
        long listId = createTestList();

        listService.addMovieToList(listId, 1L);
        listService.addMovieToList(listId, 2L);
        listService.removeMovieFromList(listId, 1L);

        List<Long> movieIds = listService.getMovieIdsByListId(listId);

        assertEquals(1, movieIds.size());
        assertFalse(movieIds.contains(1L)); // Verifies movie was removed
        assertTrue(movieIds.contains(2L)); // Verifies other movie remains
    }

    @Test
    public void getListsByAccount_shouldReturnOnlyAccountList() {
        // Checks that lists belonging to other accounts are excluded
        listService.createCustomList("My Movies");
        listService.createCustomList("Other Movies");

        List<UserList> lists = listService.getListsByAccountId(999L);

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

        long listId = createTestList();

        listService.addMovieToList(listId, 1L);
        listService.addMovieToList(listId, 2L);

        List<Long> movieIds = listService.getMovieIdsByListId(listId);

        assertNotNull(movieIds);
        assertEquals(2, movieIds.size());
        assertTrue(movieIds.contains(1L));
        assertTrue(movieIds.contains(2L));
    }

    @Test
    public void getMovieIdsByNewList_shouldReturnEmptyList_whenNewList() {
        // Checks that a newly created list contains no movies
        long listId = createTestList();

        List<Long> movieIds = listService.getMovieIdsByListId(listId);

        assertNotNull(movieIds);
        assertTrue(movieIds.isEmpty());
    }

    @Test
    public void deleteList_shouldRemoveAssociatedMovies() {
        // Checks that deleting a list also removes its movie associations

        long listId = createTestList();

        listService.addMovieToList(listId, 1L);
        listService.deleteCustomList(listId);

        assertTrue(listService.getListsByAccountId(999L).isEmpty());
        assertTrue(listService.getMovieIdsByListId(listId).isEmpty());
    }

    @Test
    public void addMovieToInvalidListTest_shouldNotModifyData_whenListInvalid() {
        // Checks that an invalid list ID does not create a new list
        int originalSize = listService.getListsByAccountId(999L).size();

        listService.addMovieToList(9999L, 1L);

        assertEquals(originalSize, listService.getListsByAccountId(999L).size());
        assertTrue(listService.getMovieIdsByListId(9999L).isEmpty());
    }

    @Test
    public void removeMovieNotInListTest_shouldKeepListUnchanged_whenMovieMissing() {
        // Checks that removing a missing movie leaves the list unchanged
        long listId = createTestList();

        listService.addMovieToList(listId, 1L);
        listService.removeMovieFromList(listId, 999L);

        List<Long> movieIds = listService.getMovieIdsByListId(listId);

        assertEquals(1, movieIds.size());
        assertTrue(movieIds.contains(1L));
    }

    @Test
    public void getListsByInvalidAccountTest() {
        // Checks that an account with no lists returns an empty list
        List<UserList> lists = listService.getListsByAccountId(9999L);

        assertNotNull(lists);
        assertTrue(lists.isEmpty());
    }
}
