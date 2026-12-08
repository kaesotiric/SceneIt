package com.example.sceneit.business.e2e_tests;

import androidx.test.espresso.intent.Intents;

import com.example.sceneit.application.Services;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.session.SessionManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class DiscoveryQueueTest
{
    @Before
    public void setup(){
        Intents.init();
        SessionManager manager = new SessionManager();
        Services.setSessionManager(manager);
        manager.startSession(new AccountInfo(1L, "test", "testman2"));
    }

    @After
    public void destroy(){
        Intents.release();
    }

    @Test
    public void mainPage_clickOnDiscoveryTab_bringToActivity(){

    }

    @Test
    public void discoveryQueue_displaysCorrectInfo(){

    }

    @Test
    public void discoveryQueue_nextButtonWorks(){

    }

    @Test
    public void discoveryQueue_ignoreButtonWorks(){

    }
}
