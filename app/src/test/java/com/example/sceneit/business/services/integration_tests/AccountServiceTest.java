package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

import android.content.Context;
import com.example.sceneit.business.domain.AccountValidationException;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.business.services.ListService;
import com.example.sceneit.business.services.account.AccountService;
import com.example.sceneit.business.services.account.AuthenticationException;
import com.example.sceneit.business.services.account.dto.AccountInfo;
import com.example.sceneit.business.services.account.dto.CreateAccountRequest;
import com.example.sceneit.business.services.account.dto.LoginRequest;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.AccountPersistenceReal;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import com.example.sceneit.persistence.stubs.MovieListPersistenceStub;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import androidx.test.ext.junit.runners.AndroidJUnit4;

@RunWith(AndroidJUnit4.class)
public class AccountServiceTest
{
    //We don't need the actual functionality of list service
    //Not sure about other classes, but it didn't really work when I tried mocking them
    @Mock
    private ListService listService;
    private AccountPersistence accountPersistence;
    private AccountService accountService;
    private MovieListPersistence movieListPersistence;

    private PasswordEncoder passwordEncoder;

    private SessionManager sessionManager;

    @Before
    public void setup()
    {
        //Required for creating our real DB
        Context context = getApplicationContext();

        passwordEncoder = new PasswordEncoder();
        sessionManager = new SessionManager();
        listService = mock(ListService.class);
        accountPersistence = new AccountPersistenceReal(context);
        movieListPersistence = new MovieListPersistenceStub(); //Stub since we don't care about the real guy in this test
        accountService = new AccountService(accountPersistence, passwordEncoder, sessionManager, listService);
    }

    //TODO: Something is up with movieListPersistence and createList()
    //So we need to change that later, but this test won't work for now
    //I'll come back later but may need help understanding the issue. I think it's the database
//    @Test
//    public void createAccount_shouldSuccessAndReturnCorrectInfo(){
//        CreateAccountRequest createAccountRequest = new CreateAccountRequest("username", "nickname", "password123");
//
//        AccountInfo accountInfo = accountService.createAccount(createAccountRequest);
//
//        assertTrue(accountInfo.getId() > 0);
//        assertEquals(createAccountRequest.getUsername(), accountInfo.getUsername());
//        assertEquals(createAccountRequest.getNickname(), accountInfo.getNickname());
//        assertEquals(sessionManager.getCurrentAccount().getId(), accountInfo.getId());
//        assertEquals(3, listService.getListsByAccount(accountInfo.getId()).size()); // watched, favourites, wishlist
//    }

    @Test
    public void createAccount_shouldThrowAccountValidationException_whenUsernameEmpty(){
        CreateAccountRequest createAccountRequest = new CreateAccountRequest(null, "nickname", "password123");

        AccountValidationException accountValidationException = assertThrows(
                AccountValidationException.class,
                () -> accountService.createAccount(createAccountRequest));
        assertEquals(AccountValidationException.Field.USERNAME, accountValidationException.getField());
    }


    @Test
    public void createAccount_shouldThrowAccountValidationException_whenNicknameEmpty(){
        CreateAccountRequest createAccountRequest = new CreateAccountRequest("username", null, "password123");

        AccountValidationException accountValidationException = assertThrows(
                AccountValidationException.class,
                () -> accountService.createAccount(createAccountRequest));
        assertEquals(AccountValidationException.Field.NICKNAME, accountValidationException.getField());
    }

    @Test
    public void createAccount_shouldThrowAccountValidationException_whenPasswordEmpty(){
        CreateAccountRequest createAccountRequest = new CreateAccountRequest("username", "nickname", null);

        AccountValidationException accountValidationException = assertThrows(
                AccountValidationException.class,
                () -> accountService.createAccount(createAccountRequest));
        assertEquals(AccountValidationException.Field.PASS_HASH, accountValidationException.getField());
    }

    @Test
    public void createAccount_shouldThrowIllegalArgumentException_whenUsernameAlreadyExists(){
        Account account = new Account(null, "username", "nickname", "password123");
        accountPersistence.insert(account);
        CreateAccountRequest createAccountRequest = new CreateAccountRequest(account.getUsername(), account.getNickname(), account.getPasswordHash());

        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount(createAccountRequest));
    }

    @Test
    public void isUsernameTaken_shouldReturnTrue_whenUsernameExists(){
        Account account = new Account(null, "username", "nickname", "password123");
        accountPersistence.insert(account);
        boolean result = accountService.isUsernameTaken(account.getUsername());
        assertTrue(result);
    }

    @Test
    public void isUsernameTaken_shouldReturnFalse_whenUsernameDoesNotExist(){
        boolean result = accountService.isUsernameTaken("NeverExistedUsername");
        assertFalse(result);
    }

    @Test
    public void login_shouldSuccessAndReturnCorrectInfo(){
        CreateAccountRequest createAccountRequest = new CreateAccountRequest("username", "nickname", "password123");
        doNothing().when(listService).createMainLists(1L); //Need to mock list service
        AccountInfo expectedAccountInfo = accountService.createAccount(createAccountRequest);
        accountService.logout(); // log out first to test for login's session behavior
        LoginRequest loginRequest = new LoginRequest(expectedAccountInfo.getUsername(), createAccountRequest.getPasswordRaw());
        AccountInfo actualAccountInfo = accountService.login(loginRequest);

        assertTrue(actualAccountInfo.getId() > 0);
        assertEquals(loginRequest.getUsername(), actualAccountInfo.getUsername());
        assertEquals(createAccountRequest.getNickname(), actualAccountInfo.getNickname());
        assertEquals(sessionManager.getCurrentAccount().getId(), actualAccountInfo.getId());
    }

    @Test
    public void login_shouldThrowAccountValidationException_whenUsernameEmpty(){
        LoginRequest loginRequest = new LoginRequest(null, "password123");

        AccountValidationException accountValidationException = assertThrows(
                AccountValidationException.class,
                () -> accountService.login(loginRequest));
        assertEquals(AccountValidationException.Field.USERNAME, accountValidationException.getField());

    }

    @Test
    public void login_shouldThrowAccountValidationException_whenPasswordEmpty(){
        LoginRequest loginRequest = new LoginRequest("username", null);

        AccountValidationException accountValidationException = assertThrows(
                AccountValidationException.class,
                () -> accountService.login(loginRequest));
        assertEquals(AccountValidationException.Field.PASS_HASH, accountValidationException.getField());
    }

    @Test
    public void login_shouldThrowAuthenticationException_whenUsernameNotFound(){
        LoginRequest loginRequest = new LoginRequest("NeverExistedUsername", "password123");

        assertThrows(AuthenticationException.class, () -> accountService.login(loginRequest));
    }

    @Test
    public void login_shouldThrowAuthenticationException_whenPasswordIncorrect(){
        CreateAccountRequest createAccountRequest = new CreateAccountRequest("username", "nickname", "password123");
        doNothing().when(listService).createMainLists(1L); //Need to mock list service
        accountService.createAccount(createAccountRequest);
        accountService.logout();
        LoginRequest loginRequest = new LoginRequest(createAccountRequest.getUsername(), "thisIsTheWrongPassword");

        assertThrows(AuthenticationException.class, () -> accountService.login(loginRequest));
    }

    @Test
    public void logout_shouldSuccess(){
        CreateAccountRequest createAccountRequest = new CreateAccountRequest("username", "nickname", "password123");
        doNothing().when(listService).createMainLists(1L); //Need to mock list service
        accountService.createAccount(createAccountRequest);
        accountService.logout();

        assertNull(sessionManager.getCurrentAccount());
    }
}
