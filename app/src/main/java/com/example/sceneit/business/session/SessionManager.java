package com.example.sceneit.business.session;

import com.example.sceneit.business.exceptions.AuthenticationException;
import com.example.sceneit.business.services.account.dto.AccountInfo;

/**
 * This class manages the login session.
 */
public class SessionManager {

    private AccountInfo currentAccount;

    public SessionManager(){
        currentAccount = null;
    }

    public void startSession(AccountInfo accountInfo){
        currentAccount = accountInfo;
    }

    public void endSession(){
        currentAccount = null;
    }

    /**
     * getter for current account logged in, allows null to be returned, meaning that no user is currently logged in.<br/>
     * when calling this method, make sure that the current application state allows users not logged in.<br/>
     * most likely to be called by ui layer.
     * @return non-sensitive user information, nullable
     */
    public AccountInfo getCurrentAccount(){
        return currentAccount;
    }

    /**
     * getter for current account logged in, doesn't allow null to be returned.<br/>
     * should be called when the application state doesn't allow no users are currently logged in.<br/>
     * most likely to be called by service methods.
     * @throws AuthenticationException when no user is currently logged in
     * @return non-null non-sensitive user information
     */
    public AccountInfo getRequiredCurrentAccount(){
        AccountInfo currentAccount = this.currentAccount; // prevent toctou
        if(currentAccount == null){
            throw new AuthenticationException("User not logged in");
        }
        return currentAccount;
    }

}
