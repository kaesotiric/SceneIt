package com.example.sceneit.application.account;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sceneit.application.ListService;
import com.example.sceneit.application.account.dto.AccountInfo;
import com.example.sceneit.application.account.dto.CreateAccountRequest;
import com.example.sceneit.application.security.PasswordEncoder;
import com.example.sceneit.domain.AccountValidationException;
import com.example.sceneit.domain.entities.Account;
import com.example.sceneit.persistence.AccountPersistenceStub;
import com.example.sceneit.persistence.MovieListPersistenceStub;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

public class AccountServiceTest {

    private AccountService accountService;
    private AccountPersistence accountPersistence;
    private MovieListPersistence movieListPersistence;
    private ListService listService;
    private PasswordEncoder passwordEncoder;
    private SessionManager sessionManager;

    @Before
    public void setUp(){
        accountPersistence = new AccountPersistenceStub();
        passwordEncoder = new PasswordEncoder();
        sessionManager = new SessionManager();
        movieListPersistence = new MovieListPersistenceStub();
        listService = new ListService(movieListPersistence);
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
        assertEquals(3, listService.getListsByAccount(accountInfo.getId()).size()); // watched, favourites, wishlist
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

}
