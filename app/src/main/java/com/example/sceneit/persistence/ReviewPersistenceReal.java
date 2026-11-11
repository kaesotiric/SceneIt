package com.example.sceneit.persistence;

import android.content.Context;

import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReviewPersistenceReal implements ReviewPersistence {
    private final String DB_URL;
    private static final DateTimeFormatter SQLITE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").withZone(ZoneOffset.UTC);

    public ReviewPersistenceReal(Context context) {
        try {
            Class.forName("org.sqldroid.SQLDroidDriver");
        } catch (ClassNotFoundException e) {
            throw new PeristenceException("SQLDroid Driver registration failed: " + e.getMessage());
        }

        String dbPath = context.getDatabasePath("review.db").getAbsolutePath();
        this.DB_URL = "jdbc:sqldroid:" + dbPath;
        String createReviewTable = "CREATE TABLE IF NOT EXISTS reviews (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "accountID INTEGER NOT NULL, movieID INTEGER NOT NULL, " +
                "createdAt TEXT NOT NULL DEFAULT (STRFTIME('%Y-%m-%d %H:%M:%f', 'NOW'))," +
                "updatedAt TEXT," +
                "rating INTEGER NOT NULL, content TEXT, " +
                "FOREIGN KEY accountID REFERENCES accounts(id) ON DELETE CASCADE; ";
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createReviewTable);
        } catch (SQLException e) {
            throw new PeristenceException("Database initialization error: " + e.getMessage());
        }
    }

    @Override
    public long addReview(Review review) {
        long generatedId = -1L;
        String insertSQL = "INSERT INTO reviews " +
                "(accountID, movieID, createdAt, rating, content) " +
                "VALUES (?, ?, ?, ?, ?);";
        String lastIdSQL = "SELECT last_insert_rowid();";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(insertSQL)) {

            stmt.setLong(1, review.getAccountId());
            stmt.setLong(2, review.getMovieId());
            stmt.setObject(3, SQLITE_FORMATTER.format(review.getCreatedAt()));
            stmt.setInt(4, review.getRating());
            stmt.setString(5, review.getContent());
            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.executeQuery(lastIdSQL)) {
                    if (rs.next()) {
                        generatedId = rs.getLong(1);
                    }
                }
            }

        } catch (SQLException e) {
            throw new PeristenceException("Failed to insert review: " + e.getMessage());
        }
        return generatedId;
    }

    //Get author info from account database when we want to present that
    @Override
    public List<Review> getReviewsByMovieID(Long movieID) {
        List<Review> reviews = new ArrayList<>();

        String selectSQL = "SELECT * FROM reviews WHERE movieID = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(selectSQL)) {
            stmt.setLong(1, movieID);

            try (ResultSet rs = stmt.executeQuery()) {
                while(rs.next()) {
                    long id = rs.getLong("id");
                    long accountID = rs.getLong("accountID");
                    Instant createdAt = LocalDateTime.parse(rs.getString("createdAt"), SQLITE_FORMATTER).toInstant(ZoneOffset.UTC);
                    Instant updatedAt = LocalDateTime.parse(rs.getString("updatedAt"), SQLITE_FORMATTER).toInstant(ZoneOffset.UTC);
                    int rating = rs.getInt("rating");
                    String content = rs.getString("content");
                    Review review = new Review(id, accountID, movieID, createdAt, updatedAt, rating, content);
                    reviews.add(review);
                }
            }

        } catch (SQLException e) {
            throw new PeristenceException("Failed to get reviews: " + e.getMessage());
        }

        return reviews;
    }

    @Override
    public void updateReview(Review review) {
        String updateSQL = "UPDATE reviews SET updatedAt = ?, rating = ?, " +
                "content = ? WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(updateSQL)) {

            stmt.setObject(1, SQLITE_FORMATTER.format(review.getUpdatedAt()));
            stmt.setInt(2, review.getRating());
            stmt.setString(3, review.getContent());
            stmt.setLong(4, review.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PeristenceException("Failed to update review: " + e.getMessage());
        }
    }


}
