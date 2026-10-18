package com.example.sceneit.domain;

public class ActorValidationException extends RuntimeException
{
    //Potential fields that were violated. Modelled after the Review class's content
    public enum Field {ID, NAME, KNOWN_FOR}

    private final Field field;
    public ActorValidationException(Field field, String message)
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
