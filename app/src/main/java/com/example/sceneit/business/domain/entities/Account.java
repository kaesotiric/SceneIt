package com.example.sceneit.business.domain.entities;

public class Account {

    private final Long id;
    private final String username;
    private final String nickname;

    private final String passwordHash;

    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from persistence layer
     * @param id the account's unique id, primary key
     * @param username the account's username
     * @param nickname the account's nickname
     * @param passwordHash the account's password, hashed
     */
    public Account(Long id, String username, String nickname, String passwordHash){
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.passwordHash = passwordHash;
    }

    public long getId(){
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNickname() {
        return nickname;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

}
