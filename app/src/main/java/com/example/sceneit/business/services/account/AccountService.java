package com.example.sceneit.business.services.account;

import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.services.lists.ListService;
import com.example.sceneit.business.dto.AccountInfo;
import com.example.sceneit.business.services.account.dto.CreateAccountRequest;
import com.example.sceneit.business.services.account.dto.LoginRequest;
import com.example.sceneit.business.security.PasswordEncoder;
import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.validators.AccountValidators;
import com.example.sceneit.business.session.SessionManager;
import com.example.sceneit.persistence.interfaces.AccountPersistence;

import java.util.Objects;

/**
 * Service class that provides account-related operations, including account creation, login, etc.
 */
public class AccountService {

    private final AccountPersistence accountPersistence;
    private final PasswordEncoder passwordEncoder;
    private final SessionManager sessionManager;
    private final ListService listService;

    /**
     * Constructs an AccountService instance
     *
     * @param accountPersistence AccountPersistence interface dependency, must not be null
     * @param passwordEncoder PasswordEncoder for password hashing, must not be null
     * @param sessionManager SessionManager that manages the currently logged in user's session, must not be null
     * @param listService ListService for auto-create default main lists, must not be null
     */
    public AccountService(AccountPersistence accountPersistence, PasswordEncoder passwordEncoder,
                          SessionManager sessionManager, ListService listService) {
        this.accountPersistence = Objects.requireNonNull(accountPersistence);
        this.passwordEncoder = Objects.requireNonNull(passwordEncoder);
        this.sessionManager = Objects.requireNonNull(sessionManager);
        this.listService = Objects.requireNonNull(listService);
    }

    // ============================== Service API ==============================

    /**
     * Creates an account if the requested username is not duplicated in database.<br/>
     * An account record would be inserted into the database if parameter valid.<br/>
     * @throws com.example.sceneit.business.domain.AccountValidationException if request contains invalid parameters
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
        Long accountId = accountPersistence.insert(account);

        AccountInfo accountInfo = new AccountInfo(accountId, account.getUsername(), account.getNickname());

        listService.createMainLists(accountId);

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
     * @throws com.example.sceneit.business.domain.AccountValidationException if request contains invalid parameters
     * @throws AuthenticationException if username not found or password incorrect
     * @return the current logged-in user's info if the user successfully logged in
     */
    public AccountInfo login(LoginRequest loginRequest){

        AccountValidators.validateUsername(loginRequest.getUsername());
        AccountValidators.validatePasswordRaw(loginRequest.getPasswordRaw());

        Account account = accountPersistence.findByUsername(loginRequest.getUsername());

        // password hashing is not implemented for now, therefore using direct comparison here
        if(account == null ||
                !passwordEncoder.matches(loginRequest.getPasswordRaw(), account.getPasswordHash())){
            throw new AuthenticationException("Incorrect username or password");
        }

        AccountInfo accountInfo = new AccountInfo(account.getId(), account.getUsername(), account.getNickname());
        sessionManager.startSession(accountInfo);

        return accountInfo;
    }

    public void logout(){
        sessionManager.endSession();
    }

    /**
     * Retrieves the information of an account given its id
     * @param accountId the id of the target account
     * @throws AccountNotFoundException if the account is not found
     * @return the target account's info
     */
    public AccountInfo getAccountInfoById(long accountId){

        Account account = accountPersistence.findById(accountId);

        if(account == null){
            throw new AccountNotFoundException("No account found corresponding to the current id");
        }

        return new AccountInfo(account.getId(), account.getUsername(), account.getNickname());
    }

    // ============================== Private Helper Method ==============================

    private boolean usernameExists(String username){
        return accountPersistence.findByUsername(username) != null;
    }

    public AccountPersistence getAccountPersistence() {
        return accountPersistence;
    }
}
