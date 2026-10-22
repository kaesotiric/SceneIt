package com.example.sceneit.business.domain;

//A special exception class for when a user breaks a rule for creating reviews
public class ReviewValidationException extends RuntimeException
{
    //Potential fields that were violated. Modelled after the Review class's content
    public enum Field {ID, ACCOUNT_ID, MOVIE_ID, CREATION_TIME, UPDATE_TIME, RATING, CONTENT}

    private final Field field;
    public ReviewValidationException(Field field, String message)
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
