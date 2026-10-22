package com.example.sceneit.business.domain.validators;

import com.example.sceneit.business.domain.AccountValidationException;

public class AccountValidators
{

    //Hard-coded illegal values for account creation. This helps with security
    //CharSequence to use the method conttains()
    public static final String[] ILLEGAL_CHARS = {" ", "\\",
            "'", "\"", "," , "/", ":", ";", "`", ".", "(",
            "{", "[", ")", "}", "]", "@", "="};

    // Bounds for minimum and maximum characters when creating an account
    // Numbers are subject to change and mostly arbitrary, but I thought these were fair starting values
    public static final int MIN_USER_CHAR_LIMIT = 4;
    public static final int PASS_MIN_CHARS = 8;

    public static void validateUsername(String username){
        if(username == null || username.isBlank())
            throw new AccountValidationException(AccountValidationException.Field.USERNAME, "Account's username cannot be empty, but is empty");
        if(username.length() < MIN_USER_CHAR_LIMIT)
            throw new AccountValidationException(AccountValidationException.Field.USERNAME, "Username must be at least " + MIN_USER_CHAR_LIMIT + " characters long.");
        for (String illegalChar : ILLEGAL_CHARS) {
            if (username.contains(illegalChar)) {
                throw new AccountValidationException(AccountValidationException.Field.USERNAME,
                        "Username cannot contain " + illegalChar + ".");
            }
        }
    }

    public static void validateNickname(String nickname){
        if(nickname == null || nickname.isBlank())
            throw new AccountValidationException(AccountValidationException.Field.NICKNAME,
                    "Account's nickname cannot be empty, but is empty");

        for (String illegalChar : ILLEGAL_CHARS) {
            if (nickname.contains(illegalChar)) {
                throw new AccountValidationException(AccountValidationException.Field.NICKNAME,
                        "Nickname cannot contain " + illegalChar + ".");
            }
        }
    }

    public static void validatePasswordRaw(String passwordRaw){
        if(passwordRaw == null || passwordRaw.isBlank())
            throw new AccountValidationException(AccountValidationException.Field.PASS_HASH,
                    "Account's password cannot be empty, but is empty");

        if(passwordRaw.length() < PASS_MIN_CHARS) {
            throw new AccountValidationException(AccountValidationException.Field.PASS_HASH, "Password must be at least " + PASS_MIN_CHARS + " characters long.");
        }

        for (String illegalChar : ILLEGAL_CHARS) {
            if (passwordRaw.contains(illegalChar)) {
                throw new AccountValidationException(AccountValidationException.Field.PASS_HASH,
                        "Password cannot contain " + illegalChar + ".");
            }
        }
    }

}
