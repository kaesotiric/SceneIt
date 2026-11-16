package com.example.sceneit.business.services;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;

import com.example.sceneit.business.domain.AccountValidationException;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.security.PasswordEncoder;
<<<<<<< app/src/test/java/com/example/sceneit/business/services/unit_tests/AccountServiceTest.java:app/src/test/java/com/example/sceneit/business/services/unit_tests/AccountServiceTest.java
import com.example.sceneit.business.services.ListService;
=======
import com.example.sceneit.business.services.account.AccountNotFoundException;
>>>>>>> app/src/test/java/com/example/sceneit/business/services/unit_tests/AccountServiceTest.java:app/src/test/java/com/example/sceneit/business/services/AccountServiceTest.java
import com.example.sceneit.business.services.account.AccountService;
import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.account.dto.CreateAccountRequest;
import com.example.sceneit.business.services.account.dto.LoginRequest;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.stubs.AccountPersistenceStub;
import com.example.sceneit.persistence.stubs.MovieListPersistenceStub;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import static org.mockito.Mockito.*;

public class AccountServiceTest {

    private AccountService accountService;
    private AccountPersistence accountPersistence;
    private MovieListPersistence movieListPersistence;
    private ListService listService;
    private PasswordEncoder passwordEncoder;
    private SessionManager sessionManager;

    @Before
    public void setUp(){
        passwordEncoder = new PasswordEncoder();
        accountPersistence = new AccountPersistenceStub(passwordEncoder);
        sessionManager = new SessionManager();
        movieListPersistence = new MovieListPersistenceStub();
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
    public void getAccountInfoById_shouldSuccess(){
        accountPersistence = mock(AccountPersistence.class);
        accountService = new AccountService(accountPersistence, passwordEncoder, sessionManager, listService);
        Account target = new Account(1L, "username", "nickname", "passwordHash");
        when(accountPersistence.findById(anyLong())).thenReturn(target);

        AccountInfo result = accountService.getAccountInfoById(1L);

        // check for argument passed
        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(accountPersistence).findById(captor.capture());
        long passedId = captor.getValue();
        assertEquals(passedId, target.getId());
        // check for result
        assertEquals(target.getId(), result.getId());
        assertEquals(target.getUsername(), result.getUsername());
        assertEquals(target.getNickname(), result.getNickname());
    }

    @Test
    public void getAccountInfoById_shouldThrowAccountNotFoundException_whenAccountNotExists(){
        accountPersistence = mock(AccountPersistence.class);
        accountService = new AccountService(accountPersistence, passwordEncoder, sessionManager, listService);
        when(accountPersistence.findById(anyLong())).thenReturn(null);

        assertThrows(AccountNotFoundException.class, () -> accountService.getAccountInfoById(1L));
    }

}
