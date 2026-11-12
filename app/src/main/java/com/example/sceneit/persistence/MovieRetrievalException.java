package com.example.sceneit.persistence;

/**
 * Thrown when movie information cannot be retrieved.
 */
public class MovieRetrievalException extends RuntimeException {

    public MovieRetrievalException(String message) {
        super(message);
    }

    public MovieRetrievalException(String message, Throwable cause) {
        super(message, cause);
    }
}
