package com.example.sceneit.domain.validators;

public class AccountValidators {

    public static void validateUsername(String username){
        if(username == null || username.isBlank())
            throw new IllegalArgumentException("Account's username cannot be empty, but is empty");
        // TODO: add more rules, maybe like length no less or longer than certain limit
    }

    public static void validateNickname(String nickname){
        if(nickname == null || nickname.isBlank())
            throw new IllegalArgumentException("Account's nickname cannot be empty, but is empty");
        // TODO: add more rules, maybe like length no less or longer than certain limit
    }

    public static void validatePasswordRaw(String passwordRaw){
        if(passwordRaw == null || passwordRaw.isBlank())
            throw new IllegalArgumentException("Account's password cannot be empty, but is empty");
        // TODO: add more rules, maybe like length no less or longer than certain limit
    }

}
