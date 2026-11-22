package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import com.example.sceneit.business.domain.AccountValidationException;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.business.services.account.AccountNotFoundException;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.services.account.AccountService;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.account.dto.CreateAccountRequest;
import com.example.sceneit.business.services.account.dto.LoginRequest;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.account.AccountPersistenceReal;
import com.example.sceneit.persistence.list.MovieListPersistenceReal;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import androidx.test.ext.junit.runners.AndroidJUnit4;

@RunWith(AndroidJUnit4.class)
public class AccountServiceTest
{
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
        accountPersistence = new AccountPersistenceReal(context);
        movieListPersistence = new MovieListPersistenceReal(context);
        listService = new ListService(movieListPersistence, sessionManager);
        accountService = new AccountService(accountPersistence, passwordEncoder, sessionManager, listService);
    }

    @Test
    public void createAccount_shouldSuccessAndReturnCorrectInfo(){
        CreateAccountRequest createAccountRequest = new CreateAccountRequest("username", "nickname", "password123");

        AccountInfo accountInfo = accountService.createAccount(createAccountRequest);

        assertTrue(accountInfo.getId() > 0);
        assertEquals(createAccountRequest.getUsername(), accountInfo.getUsername());
        assertEquals(createAccountRequest.getNickname(), accountInfo.getNickname());
        assertEquals(sessionManager.getCurrentAccount().getId(), accountInfo.getId());
        assertEquals(3, listService.getListsByAccountId(accountInfo.getId()).size()); // watched, favourites, wishlist
    }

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
        accountService.createAccount(createAccountRequest);
        accountService.logout();
        LoginRequest loginRequest = new LoginRequest(createAccountRequest.getUsername(), "thisIsTheWrongPassword");

        assertThrows(AuthenticationException.class, () -> accountService.login(loginRequest));
    }

    @Test
    public void logout_shouldSuccess(){
        CreateAccountRequest createAccountRequest = new CreateAccountRequest("username", "nickname", "password123");
        accountService.createAccount(createAccountRequest);
        accountService.logout();

        assertNull(sessionManager.getCurrentAccount());
    }

    @Test
    public void accountInfoById_shouldReturnCorrectInfo()
    {
        CreateAccountRequest createAccountRequest = new CreateAccountRequest("username", "nickname", "password123");
        accountService.createAccount(createAccountRequest);
        AccountInfo info = accountService.getAccountInfoById(1L);

        assertNotNull(info);
        assertEquals(1L, info.getId());
        assertEquals("username", info.getUsername());
        assertEquals("nickname", info.getNickname());
    }

    @Test
    public void accountInfoById_invalidId_shouldThrowError_AccountNotFoundException()
    {
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccountInfoById(-1L));
    }
}
