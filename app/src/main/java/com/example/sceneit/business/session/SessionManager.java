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

    public AccountInfo getCurrentAccount(){
        return currentAccount;
    }

    public long getRequiredAccountId(){
        if(currentAccount == null){
            throw new AuthenticationException("User not logged in");
        }
        return currentAccount.getId();
    }

}
