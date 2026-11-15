package com.example.sceneit.business.exceptions;

/**
 * Exception that should be thrown when a user is not authorized to access data or operations.<br/>
 * e.g. modifying reviews when the current user is not the author.
 */
public class AuthorizationException extends RuntimeException{
    public AuthorizationException(String message) {
        super(message);
    }
}
