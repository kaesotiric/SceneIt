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
        assertThrows(AccountValidationException.class, () -> new Account(0, "username", "nickname", "password"));
        assertThrows(AccountValidationException.class, () -> new Account(-1, "username", "nickname", "password"));
    }

    @Test
    public void constructor_shouldRejectEmptyUsername(){
        assertThrows(AccountValidationException.class, () -> new Account(1, null, "nickname", "password"));
        assertThrows(AccountValidationException.class, () -> new Account(1, "", "nickname", "password"));
    }

    @Test
    public void constructor_shouldRejectEmptyNickname(){
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", null, "password"));
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", "", "password"));
    }

    @Test
    public void constructor_shouldRejectEmptyPassword(){
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", "nickname", null));
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", "nickname", ""));
    }

    //Usernames and passwords should not have certain characters
    //Try a wide variety of different options, as there are many possibilities
    @Test
    public void constructor_rejectIllegalCharacters()
    {
        assertThrows(AccountValidationException.class, () -> new Account(1, "userna;me", "nickname", "password"));
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", "nick name", "password"));
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", "nickname", "pass\\word"));
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", ":nickname", "password"));
        assertThrows(AccountValidationException.class, () -> new Account(1, "username`", "nickname", "password"));
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", "nickname", "password "));
        assertThrows(AccountValidationException.class, () -> new Account(1, "'username", "nickname", "password"));
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", "\"nickname", "password"));
        assertThrows(AccountValidationException.class, () -> new Account(1, "username", "nickname", "pas/sword"));
    }

}
