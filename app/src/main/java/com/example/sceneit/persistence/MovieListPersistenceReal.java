package com.example.sceneit.persistence;

import android.content.Context;

import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.List;

public class MovieListPersistenceReal implements MovieListPersistence {
    private final String DB_URL;
    public MovieListPersistenceReal(Context context) {
        try {
            Class.forName("org.sqldroid.SQLDroidDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLDroid Driver registration failed: " + e.getMessage());
            // Replace with telling user the error
        }

        String dbPath = context.getDatabasePath("movieList.db").getAbsolutePath();
        this.DB_URL = "jdbc:sqldroid:" + dbPath;
        String createRelationshipTable = "CREATE TABLE IF NOT EXISTS accountListRelationship (listId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER NOT NULL, listName TEXT NOT NULL, FOREIGN KEY (userId) REFERENCES accounts(id) ON DELETE CASCADE); ";
        String createListTable = "CREATE TABLE IF NOT EXISTS movieList (listId INTEGER NOT NULL, " +
                "movieId INTEGER NOT NULL, FOREIGN KEY (listId) REFERENCES accountListRelationship(listId) ON DELETE CASCADE); ";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createRelationshipTable);
            stmt.execute(createListTable);
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            // replace with error that user can see
        }
    }

    @Override
    public void addMovieToList(long listId, long movieId) {

    }

    @Override
    public void removeMovieFromList(long listId, long movieId) {

    }

    @Override
    public List<UserList> getListsByAccount(long accountId) {
        return Collections.emptyList();
    }

    @Override
    public void createList(long userId, String name) {
        String insertSQL = "INSERT INTO accountListRelationship " +
                "(userId, listName) " +
                "VALUES (?, ?);";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(insertSQL)) {

            stmt.setLong(1, userId);
            stmt.setString(2, name);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Failed to make a list: " + e.getMessage());
            // Should be seen by user
        }
    }

    @Override
    public void deleteList(long listId) {

    }

    @Override
    public boolean listExists(long listId) {
        return false;
    }

    @Override
    public List<Long> getMovieIdsByList(long listId) {
        return Collections.emptyList();
    }
}
