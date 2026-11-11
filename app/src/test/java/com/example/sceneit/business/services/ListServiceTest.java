package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ListServiceTest {
    private ListService listService;
    private SessionManager sessionManager;
    private MovieListPersistence movieListPersistence;
    private final AccountInfo accountInfo = new AccountInfo(1L, "username", "nickname");

    @Before
    public void setUp() {
        // Initializes fresh persistence data before every test
        movieListPersistence = mock(MovieListPersistence.class);
        sessionManager = mock(SessionManager.class);
        listService = new ListService(movieListPersistence, sessionManager);
    }

    // Created custom list and returns generated ID
    private long createTestList() {
        long accountId = 999L;

        listService.createList("My Movies");

        List<UserList> lists = listService.getListsByAccount(accountId);
        long listId = lists.get(0).getListId();

        return listId;
    }

    @Test
    public void createList_shouldCreateCustomList_whenInputValid() {

        when(movieListPersistence.createList(anyLong(), anyString())).thenReturn(1L);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        String listName = "NotAList";

        UserList userList = listService.createList(listName);

        ArgumentCaptor<Long> accountIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> listNameCaptor = ArgumentCaptor.forClass(String.class);
        verify(sessionManager).getRequiredCurrentAccount();
        verify(movieListPersistence).createList(accountIdCaptor.capture(), listNameCaptor.capture());
        // check values passed to persistence
        long passedAccountId = accountIdCaptor.getValue();
        assertEquals(accountInfo.getId(), passedAccountId);
        assertEquals(listName, listNameCaptor.getValue());
        // check values returned
        assertTrue(userList.getListId() > 0);
        assertEquals(accountInfo.getId(), userList.getAccountId());
        assertEquals(listName, userList.getListName());
    }

    // TODO: if we add validations on list names, then put test for validations here

    @Test
    public void createList_shouldThrowAuthenticationException_whenUserNotLoggedIn(){

        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> listService.createList("LongLongLongList"));
    }

    @Test
    public void deleteList_shouldRemoveExistingList() {

        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        long listId = 1L;

        listService.deleteList(listId);

        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(movieListPersistence).deleteList(captor.capture());
        long passedListId = captor.getValue();
        assertEquals(listId, passedListId);
    }

    @Test
    public void deleteList_shouldThrowAuthenticationException_whenNoUserLoggedIn(){

        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> listService.deleteList(1L));
    }

    // TODO: modify the tests below after we defined the logic for the ListService methods

    @Test
    public void addMovieToList_shouldAddMovie_whenInputValid() {
        // Checks that a movie can be added to a newly created list
        long listId = createTestList(); // DRY

        listService.addMovieToList(listId, 3L);

        List<Long> movieIds = listService.getMovieIdsByList(listId);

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

        List<Long> movieIds = listService.getMovieIdsByList(listId);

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

        List<Long> movieIds = listService.getMovieIdsByList(listId);

        assertEquals(1, movieIds.size());
        assertFalse(movieIds.contains(1L)); // Verifies movie was removed
        assertTrue(movieIds.contains(2L)); // Verifies other movie remains
    }

    @Test
    public void getListsByAccount_shouldReturnOnlyAccountList() {
        // Checks that lists belonging to other accounts are excluded
        listService.createList("My Movies");
        listService.createList("Other Movies");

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

        long listId = createTestList();

        listService.addMovieToList(listId, 1L);
        listService.addMovieToList(listId, 2L);

        List<Long> movieIds = listService.getMovieIdsByList(listId);

        assertNotNull(movieIds);
        assertEquals(2, movieIds.size());
        assertTrue(movieIds.contains(1L));
        assertTrue(movieIds.contains(2L));
    }

    @Test
    public void getMovieIdsByNewList_shouldReturnEmptyList_whenNewList() {
        // Checks that a newly created list contains no movies
        long listId = createTestList();

        List<Long> movieIds = listService.getMovieIdsByList(listId);

        assertNotNull(movieIds);
        assertTrue(movieIds.isEmpty());
    }



    @Test
    public void addMovieToInvalidListTest_shouldNotModifyData_whenListInvalid() {
        // Checks that an invalid list ID does not create a new list
        int originalSize = listService.getListsByAccount(999L).size();

        listService.addMovieToList(9999L, 1L);

        assertEquals(originalSize, listService.getListsByAccount(999L).size());
        assertTrue(listService.getMovieIdsByList(9999L).isEmpty());
    }

    @Test
    public void removeMovieNotInListTest_shouldKeepListUnchanged_whenMovieMissing() {
        // Checks that removing a missing movie leaves the list unchanged
        long listId = createTestList();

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

    @Test
    public void createMainLists_shouldCreateDefaultLists() {

        when(movieListPersistence.createList(anyLong(), anyString())).thenReturn(1L);

        List<UserList> userLists = listService.createMainLists(accountInfo.getId());

        ArgumentCaptor<Long> accountIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> listNameCaptor = ArgumentCaptor.forClass(String.class);
        // check for values passed to persistence
        verify(movieListPersistence, times(3)).createList(accountIdCaptor.capture(), listNameCaptor.capture());
        List<Long> accountIdsPassed = accountIdCaptor.getAllValues();
        List<String> listNamesPassed = listNameCaptor.getAllValues();
        for (long accountIdPassed: accountIdsPassed) {
            assertEquals(accountInfo.getId(), accountIdPassed);
        }
        assertTrue(listNamesPassed.contains("Favourites"));
        assertTrue(listNamesPassed.contains("Watchlist"));
        assertTrue(listNamesPassed.contains("Watched"));
        // check for returned values
        List<String> listNamesReturned = new ArrayList<>();
        for (UserList userList : userLists){
            assertTrue(userList.getListId() > 0);
            assertEquals(accountInfo.getId(), userList.getAccountId());
            listNamesReturned.add(userList.getListName());
        }
        assertTrue(listNamesReturned.contains("Favourites"));
        assertTrue(listNamesReturned.contains("Watchlist"));
        assertTrue(listNamesReturned.contains("Watched"));
    }

}
