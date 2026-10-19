package com.example.sceneit.domain.entities;

import com.example.sceneit.persistence.AccountPersistenceStub;

public class Account {

    private Long id;
    private final String username;
    private final String nickname;

    // the hash of the password, for iteration 1 if it's too complicated to do password hashing then we can leave it for later iterations
    // when we haven't implemented password hashing yet, pretend it's hashed :)
    private String passwordHash;

    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from persistence layer
     * @param username the account's username
     * @param nickname the account's nickname
     * @param passwordHash the account's password, hashed
     * @param persistence used to add account to persistence
     */
    public Account(String username, String nickname, String passwordHash, AccountPersistenceStub persistence){
        this.username = username;
        this.nickname = nickname;
        this.passwordHash = passwordHash;
        persistence.insert(this);
    }

    public long setId(Long id) {this.id = id; return id;}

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
