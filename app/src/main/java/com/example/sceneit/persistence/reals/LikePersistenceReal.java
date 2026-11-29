package com.example.sceneit.persistence.reals;

import android.content.Context;

import com.example.sceneit.business.domain.entities.Like;
import com.example.sceneit.persistence.PersistenceException;
import com.example.sceneit.persistence.interfaces.LikePersistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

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

    }

    @Override
    public List<Like> getLikesByReviewId(long reviewId) {
        return null;
    }

    @Override
    public void updateLike(Like like) {

    }

    @Override
    public Long getAuthorIdByReviewId(long reviewId) {
        return 0L;
    }
}
