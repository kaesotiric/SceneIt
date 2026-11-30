package com.example.sceneit.persistence.reals;

import android.content.Context;

import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.PersistenceException;
import com.example.sceneit.persistence.interfaces.LikePersistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class LikePersistenceReal implements LikePersistence {

    private final String DB_URL;

    public LikePersistenceReal(Context context) {
        try {
            Class.forName("org.sqldroid.SQLDroidDriver");
        } catch (ClassNotFoundException e) {
            throw new PersistenceException("SQLDroid Driver registration failed: " + e.getMessage());
        }

        String dbPath = context.getDatabasePath("app.db").getAbsolutePath();
        this.DB_URL = "jdbc:sqldroid:" + dbPath;
        String createLikeTable = "CREATE TABLE IF NOT EXISTS likes (" +
                "accountID INTEGER NOT NULL, reviewID INTEGER NOT NULL," +
                "likeType TEXT NOT NULL, " +
                "PRIMARY KEY(accountID, reviewID), " +
                "FOREIGN KEY (accountID) REFERENCES accounts(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (reviewID) REFERENCES reviews(id) ON DELETE CASCADE);";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(createLikeTable);
        } catch (SQLException e) {
            throw new PersistenceException("Database initialization error: " + e.getMessage());
        }
    }

    @Override
    public void addLike(Like like) {
        long generatedId = -1L;
        String insertSQL = "INSERT INTO likes " +
                "(accountID, reviewID, likeType) " +
                "VALUES (?, ?, ?, ?, ?);";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
             pstmt.setLong(1, like.getAccountId());
             pstmt.setLong(2, like.getReviewId());
             pstmt.setString(3, like.getLikeType().toString());

            } catch (SQLException e) {
                throw new PersistenceException("Failed to insert like: " + e.getMessage());
            }
        }

    @Override
    public void updateLike(Like like) {
        String updateSQL = "UPDATE likes SET likeType = ? " +
                "WHERE accountId = ? AND reviewID = ?;";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(updateSQL)) {

            stmt.setString(1, like.getLikeType().toString());
            stmt.setLong(2, like.getAccountId());
            stmt.setLong(3, like.getReviewId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Failed to update like: " + e.getMessage());
        }
    }

    @Override
    public void deleteLike(Long accountId, Long reviewId) {
            String sql = "DELETE FROM likes WHERE accountID = ? AND reviewID = ?";

            try(Connection connection = DriverManager.getConnection(DB_URL);
                PreparedStatement preparedStatement = connection.prepareStatement(sql)){

                preparedStatement.setLong(1, accountId);
                preparedStatement.setLong(2, reviewId);
                preparedStatement.executeUpdate();

            }catch (SQLException e){
                throw new PersistenceException("Failed to delete like: " + e.getMessage());
            }
    }

}
