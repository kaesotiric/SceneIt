package com.example.sceneit.business.services.account;

/**
 * Exception that should be thrown when authentication encounters some error.<br/>
 * eg. incorrect username or password
 */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}
