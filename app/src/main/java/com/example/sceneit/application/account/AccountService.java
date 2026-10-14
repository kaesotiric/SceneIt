package com.example.sceneit.application.account;

import com.example.sceneit.application.account.dto.AccountInfo;
import com.example.sceneit.application.account.dto.CreateAccountRequest;
import com.example.sceneit.application.account.dto.LoginRequest;
import com.example.sceneit.application.security.PasswordEncoder;
import com.example.sceneit.domain.entities.Account;
import com.example.sceneit.domain.validators.AccountValidators;
import com.example.sceneit.persistence.AccountPersistence;

/**
 * Service class that provides account-related operations, including account creation, login, etc.
 */
public class AccountService {

    private final AccountPersistence accountPersistence;
    private final PasswordEncoder passwordEncoder;
    private final SessionManager sessionManager;

    /**
     * Constructor for AccountService
     */
    public AccountService(AccountPersistence accountPersistence, PasswordEncoder passwordEncoder,
                          SessionManager sessionManager) {
        this.accountPersistence = accountPersistence;
        this.passwordEncoder = passwordEncoder;
        this.sessionManager = sessionManager;
    }

    // ============================== Service API ==============================

    /**
     * Creates an account if the requested username is not duplicated in database.<br/>
     * An account record would be inserted into the database if parameter valid.<br/>
     * @throws IllegalArgumentException if parameter invalid, or username duplicated
     * @param createAccountRequest dto that carries the data needed from ui layer, or frontend
     */
    public AccountInfo createAccount(CreateAccountRequest createAccountRequest){

        AccountValidators.validateUsername(createAccountRequest.getUsername());
        AccountValidators.validateNickname(createAccountRequest.getNickname());
        AccountValidators.validatePasswordRaw(createAccountRequest.getPasswordRaw());

        if(usernameExists(createAccountRequest.getUsername()))
            throw new IllegalArgumentException("Username already exists, cannot create account with the same usernames");

        String passwordHash = passwordEncoder.encode(createAccountRequest.getPasswordRaw());

        Account account = new Account(null, createAccountRequest.getUsername(),
                createAccountRequest.getNickname(), passwordHash);
        accountPersistence.insert(account);

        AccountInfo accountInfo = new AccountInfo(account.getId(), account.getUsername(), account.getNickname());

        sessionManager.startSession(accountInfo);

        return accountInfo;
    }

    /**
     * Checks whether the username is already taken by registered accounts.
     * @param username the username being checked; should be validated before calling this method
     * @return true if username is already taken, false otherwise
     */
    public boolean isUsernameTaken(String username){
        return usernameExists(username);
    }

    /**
     * Allows a user to login if the user hold correct username and password.<br/>
     * {@link SessionManager} would store the current logged-in user's info once the login succeeded.
     * @param loginRequest dto that carries the data needed from ui layer, or frontend
     * @return the current logged-in user's info if the user successfully logged in
     */
    public AccountInfo login(LoginRequest loginRequest){

        AccountValidators.validateUsername(loginRequest.getUsername());
        AccountValidators.validatePasswordRaw(loginRequest.getPasswordRaw());

        // TODO: add persistence logic, wait for persistence interface, for now assume the user did entered the correct username and password
        Account account = new Account(1L, loginRequest.getUsername(), "nickname", loginRequest.getPasswordRaw());

        // password hashing is not implemented for now, therefore using direct comparison here
        if(loginRequest.getPasswordRaw().equals(account.getPasswordHash())){
            // TODO: change to custom exceptions and give clearer error messages
            throw new RuntimeException();
        }

        AccountInfo accountInfo = new AccountInfo(account.getId(), account.getUsername(), account.getNickname());
        sessionManager.startSession(accountInfo);

        return accountInfo;
    }

    public void logout(){
        sessionManager.endSession();
    }

    // ============================== Private Helper Method ==============================

    private boolean usernameExists(String username){
        return accountPersistence.findByUsername(username) != null;
    }

}
