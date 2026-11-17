package com.example.sceneit.business.services.search;

public class MovieRetrievalServiceException extends RuntimeException {
    public enum Field {SEARCH, POPULAR, NOW_PLAYING, UPCOMING, MOVIE_DETAILS, GENRES, DIRECTORS, CAST}

    private final Field field;

    public MovieRetrievalServiceException(Field field, String message) {
        super(message);
        this.field = field;
    }

    // So the UI can identify which operation failed
    public Field getField() {
        return this.field;
    }
}
