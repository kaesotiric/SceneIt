package com.example.sceneit.persistence;

import android.content.Context;

import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.persistence.interfaces.MovieListPersistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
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
        String insertSQL = "INSERT INTO movieList " +
                "(listId, movieId) " +
                "VALUES (?, ?);";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(insertSQL)) {

            stmt.setLong(1, listId);
            stmt.setLong(2, movieId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Failed to add a movie to a list: " + e.getMessage());
            // Should be seen by user
        }
    }

    @Override
    public void removeMovieFromList(long listId, long movieId) {
        String removeSQL = "DELETE FROM movieList WHERE listId = ? AND movieId = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(removeSQL)) {

            stmt.setLong(1, listId);
            stmt.setLong(2, movieId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Failed to remove a movie from a list: " + e.getMessage());
            // Should be seen by user
        }
    }

    @Override
    public List<UserList> getListsByAccount(long accountId) {
        List<UserList> lists = new ArrayList<>();
        String selectSQL = "Select listId, listName FROM accountListRelationship WHERE userId = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(selectSQL)) {

            stmt.setLong(1, accountId);

            try(ResultSet resultSet = stmt.executeQuery()) {
                while(resultSet.next()) {
                    UserList list = new UserList(resultSet.getLong("listId"), accountId, resultSet.getString("listName"));
                    lists.add(list);
                }
            }

        } catch (SQLException e) {
            System.err.println("Failed to remove a movie from a list: " + e.getMessage());
            // Should be seen by user
        }
        return lists;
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
        String removeSQL = "DELETE FROM accountListRelationship WHERE listId = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(removeSQL)) {

            stmt.setLong(1, listId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Failed to remove a list: " + e.getMessage());
            // Should be seen by user
        }
    }

    @Override
    public boolean listExists(long listId) {
        boolean listExist = false;
        String checkSQL = "SELECT 1 from accountListRelationship where listId = ? LIMIT 1";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(checkSQL)) {

            stmt.setLong(1, listId);
            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    listExist = true;
                }
            }

        } catch (SQLException e) {
            System.err.println("Failed to check if list exists: " + e.getMessage());
            // Should be seen by user
        }
        return listExist;
    }

    @Override
    public List<Long> getMovieIdsByList(long listId) {
        List<Long> movieIds = new ArrayList<>();
        String selectSQL = "Select movieId FROM movieList WHERE listId = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(selectSQL)) {

            stmt.setLong(1, listId);

            try(ResultSet resultSet = stmt.executeQuery()) {
                while(resultSet.next()) {
                    movieIds.add(resultSet.getLong("movieId"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Failed to remove a movie from a list: " + e.getMessage());
            // Should be seen by user
        }
        return movieIds;
    }
}
