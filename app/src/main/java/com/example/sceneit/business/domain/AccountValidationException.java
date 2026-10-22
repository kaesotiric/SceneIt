package com.example.sceneit.business.domain;

public class AccountValidationException extends RuntimeException
{
    //Potential fields that were violated. Modelled after the Review class's content
    public enum Field {ACCOUNT_ID, USERNAME, NICKNAME, PASS_HASH}

    private final Field field;
    public AccountValidationException(Field field, String message)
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
