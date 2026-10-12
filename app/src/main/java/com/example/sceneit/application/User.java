package com.example.sceneit.application;

public class User
{
    private String username;
    private String password;
    private String email;

    //Much more to come, like lists and reviews the user made

    public User(String username, String password, String email)
    {
        this.username = username;
        this.password = password;
        this.email = email;
    }

    //Allows user to change password (assuming valid)
    //Made private for security purposes
    private void changePassword(String newPassword)
    {
        //Validate first!

        this.password = newPassword;
    }

    //Allows user to change email (assuming valid)
    //Made private for security purposes
    private void changeEmail(String newEmail)
    {
        //Validate first!

        this.email = newEmail;
    }

}
