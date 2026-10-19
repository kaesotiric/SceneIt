package com.example.sceneit.domain.entities;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.sceneit.persistence.AccountPersistenceStub;

public class AccountTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Account account = new Account("username", "nickname", "password", new AccountPersistenceStub());
        assertEquals(1, account.getId());
        assertEquals("username", account.getUsername());
        assertEquals("nickname", account.getNickname());
        assertEquals("password", account.getPasswordHash());
    }

}
