package com.example.sceneit.domain;

public class MovieValidationException extends RuntimeException
{
    //Potential fields that were violated.
    public enum Field {MOVIE_ID, TITLE, DIRECTOR, DURATION, SUMMARY}

    private final Field field;
    public MovieValidationException(Field field, String message)
    {
        super(message);
        this.field = field;
    }

    //So the UI can properly highlight the problem
    public Field getField()
    {
        return this.field;
    }
}
