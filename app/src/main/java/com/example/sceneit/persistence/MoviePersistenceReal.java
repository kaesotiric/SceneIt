package com.example.sceneit.persistence;
import android.content.Context;

import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.Movie;
import com.example.sceneit.business.domain.entities.MovieTag;
import com.example.sceneit.persistence.interfaces.MoviePersistence;

//API imports
import uk.co.conoregan.themoviedbapi.TmdbApi;
import uk.co.conoregan.themoviedbapi.TmdbMovies;
import uk.co.conoregan.themoviedbapi.model.movies.Images;
import uk.co.conoregan.themoviedbapi.model.movies.MovieDb;
import uk.co.conoregan.themoviedbapi.tools.TmdbException;
import uk.co.conoregan.themoviedbapi.tools.appendtoresponse.MovieAppendToResponse;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.List;

public class MoviePersistenceReal implements MoviePersistence
{
    private final String DB_URL;
    public static final int NUM_MOVIES = 1000; //Lets start with 1000 movies. There are a LOT at our disposal though!

    //Create our API key
    //Uses API READ ACCESS TOKEN, not API KEY FOR MOVIE
    private final TmdbApi API_KEY = new TmdbApi("eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJlMzdmZTk5YmE0YmVlYWY0NDY0NjNhMTMyYjIzYzQwNSIsIm5iZiI6MTc5MzgwNTgwMi4yNDQsInN1YiI6IjZhZWI0ZGVhMWEwYjI3ZWEzOWFhM2EzMyIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.14P1MkxmyI4vZ89_xo7LOsDKMZotyZ59Uncwgp2IgRM");

    //Instantiate our database for movies
    //TODO: Refactor this for whatever we need because I probably didn't do it exactly right. This is just a start
    //Add more fields for our DB if we need. One thing we might want to do is refactor specifically for our posters
    public MoviePersistenceReal(Context context)
    {
        try {
            Class.forName("org.sqldroid.SQLDroidDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLDroid Driver registration failed: " + e.getMessage());
            // Replace with telling user the error
        }

        String dbPath = context.getDatabasePath("movie.db").getAbsolutePath();
        this.DB_URL = "jdbc:sqldroid:" + dbPath;
        String createMovieTable = "CREATE TABLE IF NOT EXISTS movies (movieID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, plotSummary TEXT NOT NULL, " +
                "directorID INTEGER NOT NULL, duration INTEGER NOT NULL);";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createMovieTable);
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            // replace with error that user can see
        }
    }

    //Utilizes the TMdB API and populates the database with movies automatically upon creation
    private void populate()
    {
        try
        {
            TmdbMovies movies = API_KEY.getMovies(); //Gets ALL movies from the API

            for(int i = 1; i <= NUM_MOVIES; i++)
            {
                //Get the ith movie from movies
                //MovieAppendToResponse.IMAGES also gets the respective image for this movie
                MovieDb movie = movies.getDetails(i, "en-US", MovieAppendToResponse.IMAGES);

                //We can extract the following details using their respective command
                //This API has a LOT of information, so if we need more we just have to move some things around
                String title = movie.getTitle();
                String description = movie.getOverview();
                Duration duration = Duration.ofMinutes(movie.getRuntime());

                //Whether we want this here or somewhere else is totally up to us. But we WILL have to refactor something for this
                Images images = movie.getImages();

                //Now, add it to the database!
                Movie newMovie = new Movie(i, title, -1, duration, description);
                insert(newMovie);
            }

        }
        catch(TmdbException e)
        {
            System.err.println("API Request failed: " + e.getMessage());
        }
    }

    //Inserts a given movie into the database
    private void insert(Movie movie)
    {
        String insertSQL = "INSERT INTO movies " +
                "(movieID, title, plotSummary, directorID, duration) " +
                "VALUES (?, ?, ?, ?, ?);";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(insertSQL)) {

            stmt.setLong(1, movie.getMovieId());
            stmt.setString(2, movie.getTitle());
            stmt.setString(3, movie.getPlotSummary());
            stmt.setLong(4, movie.getDirectorId());
            stmt.setInt(5, (int) movie.getDuration().toMinutes());
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Could not insert this movie - " + movie.getTitle());
        }
    }


    public List<Movie> getAllMovies() {
        return null;
    }


    public Movie getMovieById(long movieId) {
        return null;
    }

    public List<Movie> getByGenres(String genre) {
        return null;
    }

    public List<Movie> getMovieByActor(String actorName) {
        return null;
    }
    public List<Movie> getMoviesByDirectorId(long directorId) {
        return null;
    }

    public List<Director> getDirectorsByMovieId(long directorId) {
        return null;
    }

    public List<MovieTag>getGenreByMovieId(long movieId) {
        return null;
    }
    public List<Actor>getActorsByMovieId(long movieId) {
        return null;
    }
    public List<Movie> getMoviesByDirectorName(String directorName){
        return null;
    }
}
