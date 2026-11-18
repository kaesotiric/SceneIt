package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;


import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.sceneit.business.domain.ListNameValidationException;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.exceptions.AuthorizationException;
import com.example.sceneit.business.services.lists.DuplicateMovieInSameListException;
import com.example.sceneit.business.services.lists.ListNotFoundException;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.MovieListPersistenceReal;
import com.example.sceneit.persistence.MovieRetrievalException;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class ListServiceTest
{
    private ListService listService;
    private SessionManager sessionManager;

    @Before
    public void setup()
    {
        Context context = getApplicationContext();

        sessionManager = new SessionManager();
        MovieListPersistence movieListPersistence = new MovieListPersistenceReal(context); //Testing the real guy this time
        listService = new ListService(movieListPersistence, sessionManager);

        //Need to log a user in to use some functionality
        Account user = new Account(999L, "buddyboy9", "buddy", "password");
        AccountInfo account = new AccountInfo(user.getId(), user.getUsername(), user.getNickname());
        sessionManager.startSession(account);
    }

    // Created custom list and returns generated ID
    private long createTestList() {
        long accountId = 999L;

        listService.createCustomList("My Movies");

        List<UserList> lists = listService.getListsByAccountId(accountId);

        return lists.get(0).getListId();
    }

    @Test
    public void createCustomList_invalidListName_shouldThrowError_listNameValidationException()
    {
        assertThrows(ListNameValidationException.class, () -> listService.createCustomList(""));
        assertThrows(ListNameValidationException.class, () -> listService.createCustomList("My Movies\\"));
        assertThrows(ListNameValidationException.class, () -> listService.createCustomList("My Mo\nvies"));
        assertThrows(ListNameValidationException.class, () -> listService.createCustomList("\tMy Movies\\"));
        assertThrows(ListNameValidationException.class, () -> listService.createCustomList("My Mo\rvies\\"));
        assertThrows(ListNameValidationException.class, () -> listService.createCustomList(ListType.FAVOURITES.getDefaultName()));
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
            if (list.getListName().equals("Wishlist")) {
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
        long accountId = 999;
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
        //If we try that again, it should throw our custom error
        assertThrows(DuplicateMovieInSameListException.class, () -> listService.addMovieToList(listId, 1L));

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
    public void getListsByAccountId_shouldReturnDefaultLists()
    {
        listService.createMainLists(999L); //Set up the 3 main lists

        //Should return the 3 default lists
        List<UserList> lists = listService.getListsByAccountId(999L);
        assertNotNull(lists);
        assertEquals(3, lists.size());
        assertEquals(ListType.FAVOURITES.getDefaultName(), lists.get(0).getListName());
        assertEquals(ListType.WISHLIST.getDefaultName(), lists.get(1).getListName());
        assertEquals(ListType.WATCHED.getDefaultName(), lists.get(2).getListName());
    }


    @Test
    public void getListsByAccount_shouldReturnOnlyAccountList() {
        // Checks that lists belonging to other accounts are excluded
        listService.createCustomList("My Movies");

        //Make a new list but with a different account
        sessionManager.endSession();
        sessionManager.startSession(new AccountInfo(1L, "otherbuddyboy10", "buddyboybutevil"));
        listService.createCustomList("Other Movies");

        List<UserList> lists = listService.getListsByAccountId(999L);

        //Now make sure that we only have the right lists for account id 999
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

        assertThrows(ListNotFoundException.class, () -> listService.addMovieToList(9999L, 1L));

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

    @Test
    public void createCustomList_shouldThrowErrorIfNotLoggedIn() {
        sessionManager.endSession(); //Log the user out. Should not be able to create a list

        assertThrows(AuthenticationException.class, () -> listService.createCustomList("My Movies"));
    }

    @Test
    public void deleteCustomList_notLoggedIn_shouldThrowError() {
        long listId = createTestList();
        sessionManager.endSession(); //Log the user out
        assertThrows(AuthenticationException.class, () -> listService.deleteCustomList(listId));
    }

    @Test
    public void deleteCustomList_notOwnerOfList_shouldThrowError() {
        long listId = createTestList();
        sessionManager.endSession(); //Log the user out
        sessionManager.startSession(new AccountInfo(20L, "evilguy", "muehehehe")); //Log new user in
        assertThrows(AuthorizationException.class, () -> listService.deleteCustomList(listId));
    }

    @Test
    public void deleteCustomList_tryToDeleteNonCustomList_shouldThrowError() {
        listService.createMainLists(999L);
        List<UserList> lists = listService.getListsByAccountId(999L);
        long id = lists.get(0).getListId(); //Get one of the original lists
        assertThrows(AuthorizationException.class, () -> listService.deleteCustomList(id)); //Should not be able to delete it
    }

    @Test
    public void deleteCustomList_noListFound_shouldThrowError() {
        assertThrows(ListNotFoundException.class, () -> listService.deleteCustomList(-1L));
    }

    @Test
    public void renameCustomList_shouldWorkForValidInput() {
        long listId = createTestList();

        listService.renameCustomList(listId, "My Movies 2");
        List<UserList> lists = listService.getListsByAccountId(999L);

        assertEquals(1, lists.size());
        assertEquals("My Movies 2", lists.get(0).getListName());
        assertEquals(listId, lists.get(0).getListId());
    }

    @Test
    public void renameCustomList_notLoggedIn_shouldThrowError() {
        long listId = createTestList();
        sessionManager.endSession(); //Log the user out
        assertThrows(AuthenticationException.class, () -> listService.renameCustomList(listId, "List2"));
    }

    @Test
    public void renameCustomList_notOwnerOfList_shouldThrowError() {
        long listId = createTestList();
        sessionManager.endSession(); //Log the user out
        sessionManager.startSession(new AccountInfo(20L, "evilguy", "muehehehe")); //Log new user in
        assertThrows(AuthorizationException.class, () -> listService.renameCustomList(listId, "My Movies 2"));
    }

    @Test
    public void renameCustomList_tryToRenameNonCustomList_shouldThrowError() {
        listService.createMainLists(999L);
        List<UserList> lists = listService.getListsByAccountId(999L);
        long id = lists.get(0).getListId(); //Get one of the original lists
        assertThrows(AuthorizationException.class, () -> listService.renameCustomList(id, "New List")); //Should not be able to rename it
    }

    @Test
    public void renameCustomList_noListFound_shouldThrowError() {
        assertThrows(ListNotFoundException.class, () -> listService.renameCustomList(-1L, "New list"));
    }

    @Test
    public void addMovieToList_notLoggedIn_shouldThrowError() {
        long listId = createTestList();
        sessionManager.endSession(); //Log the user out
        assertThrows(AuthenticationException.class, () -> listService.addMovieToList(listId, 550L));
    }

    @Test
    public void addMovieToList_notOwnerOfList_shouldThrowError() {
        long listId = createTestList();
        sessionManager.endSession(); //Log the user out
        sessionManager.startSession(new AccountInfo(20L, "evilguy", "muehehehe")); //Log new user in
        assertThrows(AuthorizationException.class, () -> listService.addMovieToList(listId, 550L));
    }

    @Test
    public void addMovieToList_noListFound_shouldThrowError() {
        assertThrows(ListNotFoundException.class, () -> listService.addMovieToList(-1L, 550L));
    }

    @Test
    public void removeMovieFromList_notLoggedIn_shouldThrowError() {
        long listId = createTestList();
        sessionManager.endSession(); //Log the user out
        assertThrows(AuthenticationException.class, () -> listService.removeMovieFromList(listId, 550L));
    }

    @Test
    public void removeMovieFromList_notOwnerOfList_shouldThrowError() {
        long listId = createTestList();
        sessionManager.endSession(); //Log the user out
        sessionManager.startSession(new AccountInfo(20L, "evilguy", "muehehehe")); //Log new user in
        assertThrows(AuthorizationException.class, () -> listService.removeMovieFromList(listId, 550L));
    }

    @Test
    public void removeMovieFromList_noListFound_shouldThrowError() {
        assertThrows(ListNotFoundException.class, () -> listService.removeMovieFromList(-1L, 550L));
    }
}
