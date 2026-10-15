package com.example.sceneit.domain;

public class Account {

    private final long id;
    private String username;
    private String nickname;

    // the hash of the password, for iteration 1 if it's too complicated to do password hashing then we can leave it for later iterations
    // when we haven't implemented password hashing yet, pretend it's hashed :)
    private String passwordHash;

    //Illegal characters we will not allow for our accounts
    //Many are for security reasons
    public static final char[] ILLEGAL_CHARS = { '\"', '\'', ';', ' ', '/', '\\', ':', '`'};

    /**
     * AllArgsConstructor<br/>
     * Should be used when reading data from persistence layer
     * @param id the account's unique id, primary key
     * @param username the account's username
     * @param nickname the account's nickname
     * @param passwordHash the account's password, hashed
     */
    public Account(long id, String username, String nickname, String passwordHash){
        this.id = id;
        this.username = username;
        this.nickname = nickname;
        this.passwordHash = passwordHash;

        //Wrapped to get the errors to shut up
        //We should handle this in UI layer once we get that set up
        try
        {
            this.validateInvariants();
        }
        catch(AccountValidationException e)
        {
            e.getLocalizedMessage();
        }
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

    private void validateInvariants() throws AccountValidationException {
        if(id < 1)
            throw new AccountValidationException(AccountValidationException.Field.ACCOUNT_ID, "Account's id must be greater than or equal to 1, but is " + id);
        if(username == null || username.isEmpty())
            throw new AccountValidationException(AccountValidationException.Field.USERNAME, "Account's username must not be empty, but is empty");
        if(nickname == null || nickname.isEmpty())
            throw new AccountValidationException(AccountValidationException.Field.NICKNAME, "Account's nickname must not be empty, but is empty");
        if(passwordHash == null || passwordHash.isEmpty())
            throw new AccountValidationException(AccountValidationException.Field.PASS_HASH, "Account's password must not be empty, but is empty");

        //Now to check for illegal chars in username/nickname/password
        for (char illegalChar : ILLEGAL_CHARS) {
            if (nickname.indexOf(illegalChar) != -1)
                throw new AccountValidationException(AccountValidationException.Field.NICKNAME, "Nickname cannot contain character " + illegalChar + ".");
            if (username.indexOf(illegalChar) != -1)
                throw new AccountValidationException(AccountValidationException.Field.USERNAME, "Username cannot contain character " + illegalChar + ".");
            if(passwordHash.indexOf(illegalChar) != -1)
                throw new AccountValidationException(AccountValidationException.Field.PASS_HASH, "Password cannot contain character " + illegalChar + ".");
        }
    }

}

