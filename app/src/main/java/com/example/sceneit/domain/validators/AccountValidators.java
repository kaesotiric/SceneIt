package com.example.sceneit.domain.validators;

import com.example.sceneit.domain.AccountValidationException;

public class AccountValidators
{

    //Hard-coded illegal values for account creation. This helps with security
    //CharSequence to use the method conttains()
    public static final String[] ILLEGAL_CHARS = {"", " ", "\\",
            " ' ", " \" ", ",", "/", ":", ";", "`", ".", "(",
            "{", "[", ")", "}", "]", "@", "="};


    public static void validateUsername(String username){
        if(username == null || username.isBlank())
            throw new AccountValidationException(AccountValidationException.Field.USERNAME, "Account's username cannot be empty, but is empty");
        for (String illegalChar : ILLEGAL_CHARS) {
            if (username.contains(illegalChar)) {
                throw new AccountValidationException(AccountValidationException.Field.USERNAME,
                        "Username cannot contain " + illegalChar + ".");
            }
        }
        // TODO: add more rules, maybe like length no less or longer than certain limit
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
        // TODO: add more rules, maybe like length no less or longer than certain limit
    }

    public static void validatePasswordRaw(String passwordRaw){
        if(passwordRaw == null || passwordRaw.isBlank())
            throw new AccountValidationException(AccountValidationException.Field.PASS_HASH,
                    "Account's password cannot be empty, but is empty");

        for (String illegalChar : ILLEGAL_CHARS) {
            if (passwordRaw.contains(illegalChar)) {
                throw new AccountValidationException(AccountValidationException.Field.PASS_HASH,
                        "Password cannot contain " + illegalChar + ".");
            }
        }
        // TODO: add more rules, maybe like length no less or longer than certain limit
    }

}
