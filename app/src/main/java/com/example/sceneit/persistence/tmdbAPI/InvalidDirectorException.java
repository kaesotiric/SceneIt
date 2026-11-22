package com.example.sceneit.persistence.tmdbAPI;

public class InvalidDirectorException extends RuntimeException {
    public InvalidDirectorException(String message) {
        super(message);
    }
}
