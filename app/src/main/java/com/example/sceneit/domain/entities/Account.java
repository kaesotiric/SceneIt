package com.example.sceneit.domain.entities;

public class Account {

    private final Long id;
    private final String username;
    private final String nickname;

    // the hash of the password, for iteration 1 if it's too complicated to do password hashing then we can leave it for later iterations
    // when we haven't implemented password hashing yet, pretend it's hashed :)
    private final String passwordHash;

    //Hard-coded illegal values for account creation. This helps with security
    //CharSequence to use the method conttains()
    public static final String[] ILLEGAL_CHARS = {"", " ", "\\",
            " ' ", " \" ", ",", "/", ":", ";", "`", ".", "(",
            "{", "[", ")", "}", "]", "@", "="};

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
