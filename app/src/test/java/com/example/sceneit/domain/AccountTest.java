package com.example.sceneit.domain;

import org.junit.Test;

import static org.junit.Assert.*;

public class AccountTest {

    @Test
    public void constructor_shouldAcceptValidInput(){
        Account account = new Account(1, "username", "nickname", "password");
        assertEquals(1, account.getId());
        assertEquals("username", account.getUsername());
        assertEquals("nickname", account.getNickname());
        assertEquals("password", account.getPasswordHash());
    }

    @Test
    public void constructor_shouldRejectInvalidId(){
        assertThrows(IllegalArgumentException.class, () -> new Account(0, "username", "nickname", "password"));
    }

    @Test
    public void constructor_shouldRejectEmptyUsername(){
        assertThrows(IllegalArgumentException.class, () -> new Account(1, null, "nickname", "password"));
        assertThrows(IllegalArgumentException.class, () -> new Account(1, "", "nickname", "password"));
    }

    @Test
    public void constructor_shouldRejectEmptyNickname(){
        assertThrows(IllegalArgumentException.class, () -> new Account(1, "username", null, "password"));
        assertThrows(IllegalArgumentException.class, () -> new Account(1, "username", "", "password"));
    }

    @Test
    public void constructor_shouldRejectEmptyPassword(){
        assertThrows(IllegalArgumentException.class, () -> new Account(1, "username", "nickname", null));
        assertThrows(IllegalArgumentException.class, () -> new Account(1, "usermame", "nickname", ""));
    }

}
