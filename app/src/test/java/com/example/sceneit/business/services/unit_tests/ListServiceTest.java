package com.example.sceneit.business.services;

import com.example.sceneit.business.domain.ListNameValidationException;
import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.UserList;
<<<<<<< app/src/test/java/com/example/sceneit/business/services/unit_tests/ListServiceTest.java:app/src/test/java/com/example/sceneit/business/services/unit_tests/ListServiceTest.java
import com.example.sceneit.business.services.ListService;
import com.example.sceneit.persistence.stubs.MovieListPersistenceStub;
=======
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.exceptions.AuthorizationException;
import com.example.sceneit.business.services.lists.DuplicateMovieInSameListException;
import com.example.sceneit.business.services.lists.ListNotFoundException;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.session.SessionManager;
>>>>>>> app/src/test/java/com/example/sceneit/business/services/unit_tests/ListServiceTest.java:app/src/test/java/com/example/sceneit/business/services/ListServiceTest.java
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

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

    @Test
    public void createCustomList_shouldSuccessAndCreateCustomList_whenInputValid() {

        when(movieListPersistence.createList(anyLong(), anyString(), any(ListType.class))).thenReturn(1L);
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        String listName = "NotAList";
        ListType listType = ListType.CUSTOM;

        UserList userList = listService.createCustomList(listName);

        ArgumentCaptor<Long> accountIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> listNameCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<ListType> listTypeCaptor = ArgumentCaptor.forClass(ListType.class);
        verify(sessionManager).getRequiredCurrentAccount();
        verify(movieListPersistence).createList(accountIdCaptor.capture(), listNameCaptor.capture(), listTypeCaptor.capture());
        // check values passed to persistence
        long passedAccountId = accountIdCaptor.getValue();
        assertEquals(accountInfo.getId(), passedAccountId);
        assertEquals(listName, listNameCaptor.getValue());
        assertEquals(listType, listTypeCaptor.getValue());
        // check values returned
        assertTrue(userList.getListId() > 0);
        assertEquals(accountInfo.getId(), userList.getAccountId());
        assertEquals(listName, userList.getListName());
        assertEquals(listType, userList.getListType());
    }

    @Test
    public void createCustomList_shouldThrowAuthenticationException_whenUserNotLoggedIn(){

        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);

        assertThrows(AuthenticationException.class, () -> listService.createCustomList("LongLongLongList"));
    }

    @Test
    public void createCustomList_shouldThrowListNameValidationException_whenCustomListNameInvalid(){

        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);

        assertThrows(ListNameValidationException.class, () -> listService.createCustomList(null));
    }

    @Test
    public void deleteCustomList_shouldSuccessAndDeleteCustomList_whenInputValid() {

        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.CUSTOM);
        long listId = 1L;

        listService.deleteCustomList(listId);

        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(movieListPersistence).deleteList(captor.capture());
        long passedListId = captor.getValue();
        assertEquals(listId, passedListId);
    }

    @Test
    public void deleteCustomList_shouldThrowAuthenticationException_whenNoUserLoggedIn(){

        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.CUSTOM);

        assertThrows(AuthenticationException.class, () -> listService.deleteCustomList(1L));
    }

    @Test
    public void deleteCustomList_shouldThrowListNotFoundException_whenListNotFound(){

        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(null);
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.CUSTOM);

        assertThrows(ListNotFoundException.class, () -> listService.deleteCustomList(1L));
    }

    @Test
    public void deleteCustomList_shouldThrowAuthorizationException_whenCurrentUserIsNotTheOwnerOfList(){

        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId() + 1);
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.CUSTOM);

        assertThrows(AuthorizationException.class, () -> listService.deleteCustomList(1L));
    }

    @Test
    public void deleteCustomList_shouldThrowAuthorizationException_whenCurrentListIsNotCustomList(){

        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.FAVOURITES);

        assertThrows(AuthorizationException.class, () -> listService.deleteCustomList(1L));
    }

    @Test
    public void renameCustomList_shouldSuccessAndRenameList_whenInputValid(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.CUSTOM);
        long listId = 1L;
        String listName = "myNewList123";

        listService.renameCustomList(listId, listName);

        ArgumentCaptor<Long> listIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> listNameCaptor = ArgumentCaptor.forClass(String.class);
        verify(movieListPersistence).renameList(listIdCaptor.capture(), listNameCaptor.capture());
        long listIdPassed = listIdCaptor.getValue();
        assertEquals(listId, listIdPassed);
        assertEquals(listName, listNameCaptor.getValue());
    }

    @Test
    public void renameCustomList_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.CUSTOM);

        assertThrows(AuthenticationException.class, () -> listService.renameCustomList(1L, "listName"));
    }

    @Test
    public void renameCustomList_shouldThrowListNotFoundException_whenListNotFound(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(null);
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.CUSTOM);

        assertThrows(ListNotFoundException.class, () -> listService.renameCustomList(1L, "listName"));
    }

    @Test
    public void renameCustomList_shouldThrowAuthorizationException_whenUserIsNotTheOwnerOfList(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId() + 1);
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.CUSTOM);

        assertThrows(AuthorizationException.class, () -> listService.renameCustomList(1L, "listName"));
    }

    @Test
    public void renameCustomList_shouldThrowAuthorizationException_whenTargetListIsDefaultLists(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        when(movieListPersistence.getListTypeByListId(anyLong())).thenReturn(ListType.FAVOURITES);

        assertThrows(AuthorizationException.class, () -> listService.renameCustomList(1L, "listName"));
    }

    @Test
    public void addMovieToList_shouldSuccessAndAddMovie_whenInputValid() {
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        when(movieListPersistence.listContainsTargetMovieById(anyLong(), anyLong())).thenReturn(false);
        long listId = 1L, movieId = 1L;

        listService.addMovieToList(listId, movieId);

        ArgumentCaptor<Long> listIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> movieIdCaptor = ArgumentCaptor.forClass(Long.class);
        verify(movieListPersistence).addMovieToList(listIdCaptor.capture(), movieIdCaptor.capture());
        long listIdPassed = listIdCaptor.getValue(), movieIdPassed = movieIdCaptor.getValue();
        assertEquals(listId, listIdPassed);
        assertEquals(movieId, movieIdPassed);
    }

    @Test
    public void addMovieToList_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        when(movieListPersistence.listContainsTargetMovieById(anyLong(), anyLong())).thenReturn(false);

        assertThrows(AuthenticationException.class, () -> listService.addMovieToList(1L, 1L));
    }

    @Test
    public void addMovieToList_shouldThrowListNotFoundException_whenListNotExists() {
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(null);
        when(movieListPersistence.listContainsTargetMovieById(anyLong(), anyLong())).thenReturn(false);

        assertThrows(ListNotFoundException.class, () -> listService.addMovieToList(1L, 1L));
    }

    @Test
    public void addMovieToList_shouldThrowAuthorizationException_whenUserIsNotTheOwnerOfList(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId() + 1);
        when(movieListPersistence.listContainsTargetMovieById(anyLong(), anyLong())).thenReturn(false);

        assertThrows(AuthorizationException.class, () -> listService.addMovieToList(1L, 1L));
    }

    @Test
    public void addMovieToList_shouldThrowDuplicateMovieInSameListException_whenMovieAlreadyInTargetList() {
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        when(movieListPersistence.listContainsTargetMovieById(anyLong(), anyLong())).thenReturn(true);

        assertThrows(DuplicateMovieInSameListException.class, () -> listService.addMovieToList(1L, 1L));
    }

    @Test
    public void removeMovieFromList_shouldSuccessAndRemoveMovie_whenInputValid(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());
        long listId = 1L, movieId = 1L;

        listService.removeMovieFromList(listId, movieId);

        ArgumentCaptor<Long> listIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> movieIdCaptor = ArgumentCaptor.forClass(Long.class);
        verify(movieListPersistence).removeMovieFromList(listIdCaptor.capture(), movieIdCaptor.capture());
        long listIdPassed = listIdCaptor.getValue(), movieIdPassed = movieIdCaptor.getValue();
        assertEquals(listId, listIdPassed);
        assertEquals(movieId, movieIdPassed);
    }

    @Test
    public void removeMovieFromList_shouldThrowAuthenticationException_whenUserNotLoggedIn(){
        when(sessionManager.getRequiredCurrentAccount()).thenThrow(AuthenticationException.class);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId());

        assertThrows(AuthenticationException.class, () -> listService.removeMovieFromList(1L, 1L));
    }

    @Test
    public void removeMovieFromList_shouldThrowListNotFoundException_whenListNotFound(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(null);

        assertThrows(ListNotFoundException.class, () -> listService.removeMovieFromList(1L, 1L));
    }

    @Test
    public void removeMovieFromList_shouldThrowAuthorizationException_whenUserIsNotTheOwnerOfList(){
        when(sessionManager.getRequiredCurrentAccount()).thenReturn(accountInfo);
        when(movieListPersistence.getOwnerIdByListId(anyLong())).thenReturn(accountInfo.getId() + 1);

        assertThrows(AuthorizationException.class, () -> listService.removeMovieFromList(1L, 1L));
    }

    @Test
    public void getListsByAccountId_shouldSuccessAndReturnCorrectListsId() {
        long accountId = 1L;
        List<UserList> target = List.of(
                new UserList(1L, accountId, ListType.FAVOURITES.getDefaultName(), ListType.FAVOURITES),
                new UserList(2L, accountId, ListType.WISHLIST.getDefaultName(), ListType.WISHLIST),
                new UserList(3L, accountId, ListType.WATCHED.getDefaultName(), ListType.WATCHED),
                new UserList(4L, accountId, "list2", ListType.CUSTOM)
        );
        when(movieListPersistence.getListsByAccount(anyLong())).thenReturn(target);

        List<UserList> result = listService.getListsByAccountId(accountId);

        // check for arguments passed to persistence
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(movieListPersistence).getListsByAccount(captor.capture());
        long accountIdPassed = captor.getValue();
        assertEquals(accountId, accountIdPassed);
        // check for returned values
        assertEquals(target.size(), result.size());
        assertEquals(target.stream().map(UserList::getListId).collect(Collectors.toSet()), result.stream().map(UserList::getListId).collect(Collectors.toSet()));
        assertEquals(target.stream().map(UserList::getAccountId).collect(Collectors.toSet()), result.stream().map(UserList::getAccountId).collect(Collectors.toSet()));
        assertEquals(target.stream().map(UserList::getListName).collect(Collectors.toSet()), result.stream().map(UserList::getListName).collect(Collectors.toSet()));
        assertEquals(target.stream().map(UserList::getListType).collect(Collectors.toSet()), result.stream().map(UserList::getListType).collect(Collectors.toSet()));
    }

    @Test
    public void getMovieIdsByListId_shouldSuccessAndReturnCorrectValues() {
        long listId = 1L;
        List<Long> target = List.of(1L, 2L, 3L, 4L, 5L);
        when(movieListPersistence.getMovieIdsByList(anyLong())).thenReturn(target);

        List<Long> result = listService.getMovieIdsByListId(listId);

        // check for arguments passed to persistence
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(movieListPersistence).getMovieIdsByList(captor.capture());
        long listIdPassed = captor.getValue();
        assertEquals(listId, listIdPassed);
        // check for returned values
        assertEquals(target.size(), result.size());
        assertEquals(new HashSet<>(target), new HashSet<>(result));
    }

    @Test
    public void getMovieIdsByListId_shouldReturnEmptyList_whenListEmpty() {
        long listId = 1L;
        when(movieListPersistence.getMovieIdsByList(anyLong())).thenReturn(List.of());

        List<Long> result = listService.getMovieIdsByListId(listId);

        // argument passed is tested above, so no need to test it again
        assertTrue(result.isEmpty());
    }

    @Test
    public void createMainLists_shouldCreateDefaultLists() {

        when(movieListPersistence.createList(anyLong(), anyString(), any(ListType.class))).thenReturn(1L);

        List<UserList> userLists = listService.createMainLists(accountInfo.getId());

        ArgumentCaptor<Long> accountIdCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<String> listNameCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<ListType> listTypeCaptor = ArgumentCaptor.forClass(ListType.class);
        // check for values passed to persistence
        verify(movieListPersistence, times(3)).createList(accountIdCaptor.capture(), listNameCaptor.capture(), listTypeCaptor.capture());
        List<Long> accountIdsPassed = accountIdCaptor.getAllValues();
        List<String> listNamesPassed = listNameCaptor.getAllValues();
        List<ListType> listTypesPassed = listTypeCaptor.getAllValues();
        for (long accountIdPassed: accountIdsPassed) {
            assertEquals(accountInfo.getId(), accountIdPassed);
        }
        for (ListType listType : ListType.values()){
            if(listType == ListType.CUSTOM){
                continue;
            }
            assertTrue(listNamesPassed.contains(listType.getDefaultName()));
            assertTrue(listTypesPassed.contains(listType));
        }
        // check for returned values
        List<String> listNamesReturned = new ArrayList<>();
        List<ListType> listTypesReturned = new ArrayList<>();
        for (UserList userList : userLists){
            assertTrue(userList.getListId() > 0);
            assertEquals(accountInfo.getId(), userList.getAccountId());
            listNamesReturned.add(userList.getListName());
            listTypesReturned.add(userList.getListType());
        }
        for (ListType listType : ListType.values()){
            if(listType == ListType.CUSTOM){
                continue;
            }
            assertTrue(listNamesReturned.contains(listType.getDefaultName()));
            assertTrue(listTypesReturned.contains(listType));
        }
    }

}
