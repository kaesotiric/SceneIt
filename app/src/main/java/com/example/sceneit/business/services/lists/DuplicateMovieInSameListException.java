package com.example.sceneit.business.services.lists;

public class DuplicateMovieInSameListException extends RuntimeException {
    public DuplicateMovieInSameListException(String message) {
        super(message);
    }
}
