package com.example.sceneit.business.domain.entities.unit_tests;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sceneit.business.domain.entities.Account;

public class AccountTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Account account = new Account(1L, "username", "nickname", "password");
        assertEquals(1, account.getId());
        assertEquals("username", account.getUsername());
        assertEquals("nickname", account.getNickname());
        assertEquals("password", account.getPasswordHash());
    }

}
