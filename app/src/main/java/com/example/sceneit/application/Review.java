package com.example.sceneit.application;

public class Review
{
    private String title; //Title of the review
    private String body; //What is the review about?
    private double rating; //Out of 10 (?)
    private User author; //Who made the review?

    public Review(String title, String body, User author, double rating)
    {
        this.title = title;
        this.author = author;
        this.body = body;
        this.rating = rating;
    }
}
