package com.example.sceneit.domain.validators;

import static org.junit.Assert.*;

import org.junit.Test;

public class AccountValidatorsTest {

    @Test
    public void validateUsername_shouldAcceptValidUsername(){
        // if no exception thrown, passes the test, since there are no return values
        AccountValidators.validateUsername("username123");
    }

    @Test
    public void validateUsername_shouldRejectEmptyUsername(){
        assertThrows(IllegalArgumentException.class, () -> AccountValidators.validateUsername(null));
        assertThrows(IllegalArgumentException.class, () -> AccountValidators.validateUsername(""));
        assertThrows(IllegalArgumentException.class, () -> AccountValidators.validateUsername("  "));
    }

    @Test
    public void validateNickname_shouldAcceptValidNickname(){
        // if no exception thrown, passes the test, since there are no return values
        AccountValidators.validateNickname("nickname123");
    }

    @Test
    public void validateNickname_shouldRejectEmptyNickname(){
        assertThrows(IllegalArgumentException.class, () -> AccountValidators.validateNickname(null));
        assertThrows(IllegalArgumentException.class, () -> AccountValidators.validateNickname(""));
        assertThrows(IllegalArgumentException.class, () -> AccountValidators.validateNickname("   "));
    }

    @Test
    public void validatePasswordRaw_shouldAcceptValidPassword(){
        // if no exception thrown, passes the test, since there are no return values
        AccountValidators.validatePasswordRaw("PaSsWoRd123$");
    }

    @Test
    public void validatePasswordRaw_shouldRejectEmptyPassword(){
        assertThrows(IllegalArgumentException.class, () -> AccountValidators.validatePasswordRaw(null));
        assertThrows(IllegalArgumentException.class, () -> AccountValidators.validatePasswordRaw(""));
        assertThrows(IllegalArgumentException.class, () -> AccountValidators.validatePasswordRaw("   "));
    }

}
