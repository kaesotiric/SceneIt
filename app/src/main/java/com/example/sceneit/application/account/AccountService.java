package com.example.sceneit.application.account;

import com.example.sceneit.application.security.PasswordEncoder;
import com.example.sceneit.domain.entities.Account;
import com.example.sceneit.domain.validators.AccountValidators;
import com.example.sceneit.persistence.AccountPersistence;
import com.example.sceneit.persistence.AccountPersistenceStub;

/**
 * Service class that provides account-related operations, including account creation, login, etc.
 */
public class AccountService {

    private final AccountPersistenceStub accountPersistence;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor for AccountService
     */
    public AccountService(AccountPersistenceStub accountPersistence, PasswordEncoder passwordEncoder) {
        this.accountPersistence = accountPersistence;
        this.passwordEncoder = passwordEncoder;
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

        String passwordHash = passwordEncoder.encode(createAccountRequest.getPasswordRaw());

        Account account = new Account(createAccountRequest.getUsername(),
                createAccountRequest.getNickname(), passwordHash, accountPersistence);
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
        return accountPersistence.findByUsername(username) != null;
    }

}
