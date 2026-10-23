package com.example.sceneit.business.services.account.dto;

/**
 * Holds insensitive data of a user/<br/>
 * Should be used after account creation or login to maintain the user's session.
 */
public class AccountInfo {

    private final long id;
    private final String username;
    private final String nickname;

    public AccountInfo(long id, String username, String nickname) {
        this.id = id;
        this.username = username;
        this.nickname = nickname;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNickname() {
        return nickname;
    }
}
