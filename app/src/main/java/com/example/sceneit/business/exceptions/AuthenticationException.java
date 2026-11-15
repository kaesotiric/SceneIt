package com.example.sceneit.business.exceptions;

/**
 * Exception that should be thrown when a user cannot be authenticated or their authenticated identity
 *      cannot be established.<br/>
 * e.g. incorrect credentials (username, password) when authenticating
 *      or unauthenticated access to operations requiring authentication.
 */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}
