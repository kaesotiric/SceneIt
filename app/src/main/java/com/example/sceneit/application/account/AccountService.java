package com.example.sceneit.application.account;

import com.example.sceneit.domain.entities.Account;
import com.example.sceneit.domain.validators.AccountValidators;

/**
 * Service class that provides account-related operations, including account creation, login, etc.
 */
public class AccountService {

    // TODO: add persistence layer dependency (interface)
    // private final AccountPersistence accountPersistence

    /**
     * Constructor for AccountService
     * @deprecated Since persistence layer dependency interface hasn't implemented yet, don't always depend on this signature
     */
    public AccountService(/*TODO: add persistence layer dependency (interface)*/
            /*AccountPersistence accountPersistence*/) {
    }

    // ============================== Service API ==============================

    /**
     * Creates an account if the requested username is not duplicated in database.<br/>
     * An account record would be inserted into the database if parameter valid.<br/>
     * @throws IllegalArgumentException if parameter invalid, or username duplicated
     * @param createAccountRequest dto that carries the data needed from ui layer, or frontend
     */
    public void createAccount(CreateAccountRequest createAccountRequest){

        AccountValidators.validateUsername(createAccountRequest.getUsername());
        AccountValidators.validateNickname(createAccountRequest.getNickname());
        AccountValidators.validatePasswordRaw(createAccountRequest.getPasswordRaw());

        if(usernameExists(createAccountRequest.getUsername()))
            throw new IllegalArgumentException("Username already exists, cannot create account with the same usernames");

        // TODO: hash password, maybe implement in future iterations; for now, assume it's hashed
        String passwordHash = createAccountRequest.getPasswordRaw();

        Account account = new Account(null, createAccountRequest.getUsername(),
                createAccountRequest.getNickname(), passwordHash);
        // TODO: add persistence logic, wait for persistence interface


    }

    /**
     * Checks whether the username is already taken by registered accounts.
     * @param username the username being checked; should be validated before calling this method
     * @return true if username is already taken, false otherwise
     */
    public boolean isUsernameTaken(String username){
        return usernameExists(username);
    }

    // ============================== Private Helper Method ==============================

    private boolean usernameExists(String username){
        // TODO: add persistence logic for query, wait for persistence interface; return false for now
        return false;
    }

}
