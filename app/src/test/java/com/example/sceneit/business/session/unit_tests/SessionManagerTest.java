package com.example.sceneit.business.session.unit_tests;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sceneit.business.services.account.dto.AccountInfo;
import com.example.sceneit.business.session.SessionManager;

public class SessionManagerTest {

    SessionManager sessionManager;

    @Before
    public void setUp(){
        this.sessionManager = new SessionManager();
    }

    @Test
    public void constructor_shouldSetCurrentAccountToNull(){
        // SessionManager constructor called in setUp()
        assertNull(sessionManager.getCurrentAccount());
    }

    @Test
    public void startSession_shouldSetCorrectInfo(){
        AccountInfo expected = new AccountInfo(1L, "username", "nickname");
        sessionManager.startSession(expected);
        AccountInfo actual = sessionManager.getCurrentAccount();

        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getUsername(), actual.getUsername());
        assertEquals(expected.getNickname(), actual.getNickname());
    }

    @Test
    public void endSession_shouldResetCurrentAccountToNull(){
        AccountInfo accountInfo = new AccountInfo(1L, "username", "nickname");
        sessionManager.startSession(accountInfo);
        sessionManager.endSession();

        assertNull(sessionManager.getCurrentAccount());
    }
}
