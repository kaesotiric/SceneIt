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
import uk.co.conoregan.themoviedbapi.tools.TmdbException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class MoviePersistenceReal implements MoviePersistence
{
    private final String DB_URL;

    //Create our API key
    private final TmdbApi API_KEY = new TmdbApi("KEY_GOES_HERE");

    //Instantiate our database for movies
    //TODO: Refactor this for whatever we need because I probably didn't do it exactly right. This is just a start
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
    private void populate() {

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
