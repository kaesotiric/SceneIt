package com.example.sceneit.persistence;
import android.content.Context;

import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.business.domain.entities.Actor;
import com.example.sceneit.business.domain.entities.Director;
import com.example.sceneit.business.domain.entities.SceneItMovie;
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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.List;
import com.example.sceneit.BuildConfig;

// TODO: Will delete soon!
public class MoviePersistenceReal implements MoviePersistence
{
    private final String DB_URL;
    public static final int NUM_MOVIES = 1000; //Lets start with 1000 movies. There are a LOT at our disposal though!

    //Create our API key
    //Uses API READ ACCESS TOKEN, not API KEY FOR MOVIE
    private final TmdbApi API_KEY = new TmdbApi(BuildConfig.TMDB_READ_TOKEN);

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
                SceneItMovie newSceneItMovie = new SceneItMovie(i, title, -1, duration, description);
                insert(newSceneItMovie);
            }

        }
        catch(TmdbException e)
        {
            System.err.println("API Request failed: " + e.getMessage());
        }
    }

    //Inserts a given movie into the database
    private void insert(SceneItMovie sceneItMovie)
    {
        String insertSQL = "INSERT INTO movies " +
                "(movieID, title, plotSummary, directorID, duration) " +
                "VALUES (?, ?, ?, ?, ?);";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(insertSQL)) {

            stmt.setLong(1, sceneItMovie.getMovieId());
            stmt.setString(2, sceneItMovie.getTitle());
            stmt.setString(3, sceneItMovie.getPlotSummary());
            stmt.setLong(4, sceneItMovie.getDirectorId());
            stmt.setInt(5, (int) sceneItMovie.getDuration().toMinutes());
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Could not insert this movie - " + sceneItMovie.getTitle());
        }
    }


    public List<SceneItMovie> getAllMovies() {
        return null;
    }


    public SceneItMovie getMovieById(long movieId)
    {
        SceneItMovie movie = null;
        String selectSQL = "SELECT id, nickname, passwordHash FROM movies WHERE id = ?;";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {

            pstmt.setLong(1, movieId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    //Get the duration ahead of time, since we need to convert to Duration class
                    Duration duration = Duration.ofMinutes(rs.getInt("duration"));

                    //Map the database columns to a new Movie object instance
                    movie = new SceneItMovie(rs.getLong("movieID"), rs.getString("title")
                    , rs.getLong("directorID"), duration, rs.getString("plotSummary"));
                }
            }

        } catch (SQLException e) {
            throw new PeristenceException("Failed to get account: " + e.getMessage());
        }
        return movie;
    }

    public List<SceneItMovie> getByGenres(String genre) {
        return null;
    }

    public List<SceneItMovie> getMovieByActor(String actorName) {
        return null;
    }
    public List<SceneItMovie> getMoviesByDirectorId(long directorId) {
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
    public List<SceneItMovie> getMoviesByDirectorName(String directorName){
        return null;
    }
}
