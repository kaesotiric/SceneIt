package com.example.sceneit.application.account;

import com.example.sceneit.domain.entities.Account;
import com.example.sceneit.domain.validators.AccountValidators;

/**
 * Service class that provides account-related operations, including account creation, login, etc.
 */
public class AccountService {

    // TODO: add persistence layer

    public AccountService() {
    }

    public void createAccount(CreateAccountRequest createAccountRequest){

        // validate inputs
        AccountValidators.validateUsername(createAccountRequest.getUsername());
        AccountValidators.validateNickname(createAccountRequest.getNickname());
        AccountValidators.validatePasswordRaw(createAccountRequest.getPasswordRaw());

        // TODO: hash password; for now, assume it's hashed
        String passwordHash = createAccountRequest.getPasswordRaw();

        Account account = new Account(null, createAccountRequest.getUsername(),
                createAccountRequest.getNickname(), passwordHash);

        // TODO: add persistence logic, wait for persistence interface


    }

}
