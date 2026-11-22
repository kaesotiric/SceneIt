package com.example.sceneit.persistence.reals;

import android.content.Context;

import com.example.sceneit.business.domain.entities.ListType;
import com.example.sceneit.business.domain.entities.UserList;
import com.example.sceneit.persistence.PersistenceException;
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
            throw new PersistenceException("SQLDroid Driver registration failed: " + e.getMessage());
        }

        String dbPath = context.getDatabasePath("app.db").getAbsolutePath();
        this.DB_URL = "jdbc:sqldroid:" + dbPath;
        String createRelationshipTable = "CREATE TABLE IF NOT EXISTS accountListRelationship (listId INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER NOT NULL, listName TEXT NOT NULL, listType TEXT NOT NULL, FOREIGN KEY (userId) REFERENCES accounts(id) ON DELETE CASCADE); ";
        String createListTable = "CREATE TABLE IF NOT EXISTS movieList (listId INTEGER NOT NULL, " +
                "movieId INTEGER NOT NULL, FOREIGN KEY (listId) REFERENCES accountListRelationship(listId) ON DELETE CASCADE); ";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(createRelationshipTable);
            stmt.execute(createListTable);
        } catch (SQLException e) {
            throw new PersistenceException("Database initialization error: " + e.getMessage());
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
            throw new PersistenceException("Failed to add movies to a list: " + e.getMessage());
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
            throw new PersistenceException("Failed to remove movie from a list: " + e.getMessage());
        }
    }

    @Override
    public List<UserList> getListsByAccount(long accountId) {
        List<UserList> lists = new ArrayList<>();
        String selectSQL = "Select listId, listName, listType FROM accountListRelationship WHERE userId = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(selectSQL)) {

            stmt.setLong(1, accountId);

            try(ResultSet resultSet = stmt.executeQuery()) {
                while(resultSet.next()) {
                    UserList list = new UserList(resultSet.getLong("listId"), accountId,
                            resultSet.getString("listName"), ListType.fromString(resultSet.getString("listType")));
                    lists.add(list);
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Failed to get list based off of account: " + e.getMessage());
        }
        return lists;
    }

    @Override
    public long createList(long userId, String name, ListType listType) {
        long generatedId = -1L;
        String insertSQL = "INSERT INTO accountListRelationship (userId, listName, listType) VALUES (?, ?, ?);";
        String lastIdSQL = "SELECT last_insert_rowid();";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(insertSQL);
             Statement stmt = conn.createStatement()) {

            pstmt.setLong(1, userId);
            pstmt.setString(2, name);
            pstmt.setString(3, listType.name());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.executeQuery(lastIdSQL)) {
                    if (rs.next()) {
                        generatedId = rs.getLong(1);
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenceException("Failed to make a list: " + e.getMessage());
        }
        return generatedId;
    }

    @Override
    public void deleteList(long listId) {
        String removeSQL = "DELETE FROM accountListRelationship WHERE listId = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(removeSQL)) {

            stmt.setLong(1, listId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Failed to delete a list: " + e.getMessage());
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
            throw new PersistenceException("Failed to check if list exists: " + e.getMessage());
        }
        return listExist;
    }

    @Override
    public boolean listContainsTargetMovieById(long listId, long movieId){
        boolean contains = false;
        String sql = "SELECT COUNT(*) AS count FROM movieList WHERE listId = ? AND movieId = ?";

        try(Connection connection = DriverManager.getConnection(DB_URL);
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setLong(1, listId);
            preparedStatement.setLong(2, movieId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                int count = resultSet.getInt("count");
                if(count != 0){
                    contains = true;
                }
            }
        }catch (SQLException e){
            throw new PersistenceException("Failed to check if target movie exists in target list: " + e.getMessage());
        }
        return contains;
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
            throw new PersistenceException("Failed to get movie ids from a list: " + e.getMessage());
        }
        return movieIds;
    }

    @Override
    public Long getOwnerIdByListId(long listId){
        Long result = null;
        String sql = "SELECT userId FROM accountListRelationship WHERE listId = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL);
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setLong(1, listId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                result = resultSet.getLong("userId");
            }

        }catch (SQLException e){
            throw new PersistenceException("Failed to get owner id of the list: " + e.getMessage());
        }
        return result;
    }

    @Override
    public ListType getListTypeByListId(long listId){
        ListType result = null;
        String sql = "SELECT listType FROM accountListRelationship WHERE listId = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL);
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setLong(1, listId);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                String listTypeStr = resultSet.getString("listType");
                result = ListType.fromString(listTypeStr);
            }

        }catch (SQLException e){
            throw new PersistenceException("Failed to get list type of the list: " + e.getMessage());
        }
        return result;
    }

    @Override
    public void renameList(long listId, String listName){
        String sql = "UPDATE accountListRelationship SET listName = ? WHERE listId = ?";

        try(Connection connection = DriverManager.getConnection(DB_URL);
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setString(1, listName);
            preparedStatement.setLong(2, listId);
            preparedStatement.executeUpdate();

        }catch (SQLException e){
            throw new PersistenceException("Failed to rename the list: " + e.getMessage());
        }
    }

}
