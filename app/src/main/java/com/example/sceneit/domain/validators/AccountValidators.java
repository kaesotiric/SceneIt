package com.example.sceneit.domain.validators;

import com.example.sceneit.domain.AccountValidationException;
import com.example.sceneit.domain.entities.Account;

public class AccountValidators {

    public static void validateUsername(String username){
        if(username == null || username.isBlank())
            throw new AccountValidationException(AccountValidationException.Field.USERNAME, "Account's username cannot be empty, but is empty");
        for(int i = 0; i < Account.ILLEGAL_CHARS.length; i++)
        {
            if(username.contains(Account.ILLEGAL_CHARS[i]))
            {
                throw new AccountValidationException(AccountValidationException.Field.USERNAME,
                        "Username cannot contain " + Account.ILLEGAL_CHARS[i] + ".");
            }
        }
        // TODO: add more rules, maybe like length no less or longer than certain limit
    }

    public static void validateNickname(String nickname){
        if(nickname == null || nickname.isBlank())
            throw new AccountValidationException(AccountValidationException.Field.NICKNAME,
                    "Account's nickname cannot be empty, but is empty");

        for(int i = 0; i < Account.ILLEGAL_CHARS.length; i++)
        {
            if(nickname.contains(Account.ILLEGAL_CHARS[i]))
            {
                throw new AccountValidationException(AccountValidationException.Field.NICKNAME,
                        "Nickname cannot contain " + Account.ILLEGAL_CHARS[i] +".");
            }
        }
        // TODO: add more rules, maybe like length no less or longer than certain limit
    }

    public static void validatePasswordRaw(String passwordRaw){
        if(passwordRaw == null || passwordRaw.isBlank())
            throw new AccountValidationException(AccountValidationException.Field.PASS_HASH,
                    "Account's password cannot be empty, but is empty");

        for(int i = 0; i < Account.ILLEGAL_CHARS.length; i++)
        {
            if(passwordRaw.contains(Account.ILLEGAL_CHARS[i]))
            {
                throw new AccountValidationException(AccountValidationException.Field.PASS_HASH,
                        "Password cannot contain " + Account.ILLEGAL_CHARS[i] +".");
            }
        }
        // TODO: add more rules, maybe like length no less or longer than certain limit
    }

}
