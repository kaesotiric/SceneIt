package com.example.sceneit.domain;

public class MovieTagValidationException extends RuntimeException
{
    //Potential fields that were violated. Modelled after the Review class's content
    public enum Field {ID, GENRE}

    private final Field field;
    public MovieTagValidationException(Field field, String message)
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
