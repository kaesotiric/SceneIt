package com.example.sceneit.business.domain.entities;

public class MoviePreview {
    private final long movieId;
    private final String title;
    private final String overview;
    private final String posterUrl;
    private final Double rating; // Using Double bc tmdb might return a null rating value
    // TODO - If time permits I can try to add popularity (from tmdb) or locally so search results can be ranked the search by popularity
    public MoviePreview(long movieId, String title,String overview, String posterUrl,Double rating) {
        this.movieId = movieId;
        this.title = title;
        this.overview = overview;
        this.posterUrl = posterUrl;
        this.rating = rating;
    }
    public long getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public String getOverview() {
        return overview;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public Double getRating() {
        return rating;
    }
}
