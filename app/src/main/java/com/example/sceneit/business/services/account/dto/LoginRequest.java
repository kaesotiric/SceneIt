package com.example.sceneit.business.services.account.dto;

/**
 * Holds the data required a user to login
 */
public class LoginRequest {

    private final String username;
    private final String passwordRaw;

    public LoginRequest(String username, String passwordRaw) {
        this.username = username;
        this.passwordRaw = passwordRaw;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordRaw() {
        return passwordRaw;
    }
}
