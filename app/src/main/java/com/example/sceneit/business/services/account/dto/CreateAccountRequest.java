package com.example.sceneit.business.services.account.dto;

/**
 * Holds the data required to register an account
 */
public class CreateAccountRequest {

    private final String username;
    private final String nickname;
    private final String passwordRaw;

    public CreateAccountRequest(String username, String nickname, String passwordRaw) {
        this.username = username;
        this.nickname = nickname;
        this.passwordRaw = passwordRaw;
    }

    public String getUsername() {
        return username;
    }

    public String getNickname() {
        return nickname;
    }

    public String getPasswordRaw() {
        return passwordRaw;
    }
}
