package com.example.sceneit.business.services.integration_tests;

import static androidx.test.core.app.ApplicationProvider.getApplicationContext;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import com.example.sceneit.business.domain.AccountValidationException;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.business.services.ListService;
import com.example.sceneit.business.services.account.AccountService;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.AccountPersistenceReal;
import com.example.sceneit.persistence.MovieListPersistenceReal;
import com.example.sceneit.persistence.interfaces.AccountPersistence;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import androidx.test.ext.junit.runners.AndroidJUnit4;

@RunWith(AndroidJUnit4.class)
public class AccountServiceTest
{
    private AccountPersistence accountPersistence;
    private AccountService accountService;
    private MovieListPersistence movieListPersistence;
    private ListService listService;
    private PasswordEncoder passwordEncoder;
    private SessionManager sessionManager;

    @Before
    public void setup()
    {
        Context context = getApplicationContext();

        //This time, we're using the real database
        passwordEncoder = new PasswordEncoder();
        sessionManager = new SessionManager();
        accountPersistence = new AccountPersistenceReal(context);
        movieListPersistence = new MovieListPersistenceReal(context);
        listService = new ListService(movieListPersistence);
        accountService = new AccountService(accountPersistence, passwordEncoder, sessionManager, listService);
    }

    @Test
    public void createAccount_addsToDatabaseCorrectly()
    {
        Account user = new Account(1L, "Mark136", "MarketPliers", "blahblahblah");
        accountPersistence.insert(user);

        Account saved = accountPersistence.findByUsername("Mark136");
        assertEquals("Mark136", saved.getUsername());
    }

    @Test
    public void isUsernameTaken_shouldReturnTrue()
    {
        Account user = new Account(1L, "Mark136", "MarketPliers", "blahblahblah");
        accountPersistence.insert(user);
        boolean result = accountService.isUsernameTaken("Mark136");
        assertTrue(result);
    }

    @Test
    public void isUsernameTaken_shouldReturnFalse()
    {
        Account user = new Account(1L, "Mark136", "MarketPliers", "blahblahblah");
        accountPersistence.insert(user);
        boolean result = accountService.isUsernameTaken("Goober222");
        assertFalse(result);
    }


}
