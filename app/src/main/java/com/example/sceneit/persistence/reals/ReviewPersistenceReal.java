package com.example.sceneit.persistence.reals;

import android.content.Context;

import com.example.sceneit.business.domain.entities.LikeType;
import com.example.sceneit.business.domain.entities.Review;
import com.example.sceneit.persistence.PersistenceException;
import com.example.sceneit.persistence.dto.ParentReviewSummary;
import com.example.sceneit.persistence.dto.ReviewDetails;
import com.example.sceneit.persistence.dto.ReviewLike;
import com.example.sceneit.persistence.dto.ReviewWithParent;
import com.example.sceneit.persistence.interfaces.ReviewPersistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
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
            throw new PersistenceException("SQLDroid Driver registration failed: " + e.getMessage());
        }

        String dbPath = context.getDatabasePath("app.db").getAbsolutePath();
        this.DB_URL = "jdbc:sqldroid:" + dbPath;
        String createReviewTable = "CREATE TABLE IF NOT EXISTS reviews (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "accountID INTEGER NOT NULL, parentReviewID INTEGER, movieID INTEGER, " +
                "createdAt TEXT NOT NULL DEFAULT (STRFTIME('%Y-%m-%d %H:%M:%f', 'NOW'))," +
                "updatedAt TEXT, " +
                "rating INTEGER, content TEXT, " +
                "CHECK((parentReviewID IS NULL AND movieID IS NOT NULL AND rating IS NOT NULL)" +
                "OR (parentReviewID IS NOT NULL AND movieID IS NULL AND rating IS NULL)), " +
                "FOREIGN KEY (accountID) REFERENCES accounts(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (parentReviewID) REFERENCES review(id) ON DELETE CASCADE);";
        // rating is set to 0 for a comment
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute(createReviewTable);
        } catch (SQLException e) {
            throw new PersistenceException("Database initialization error: " + e.getMessage());
        }
    }

    @Override
    public long addReview(Review review) {
        long generatedId = -1L;
        String insertSQL = "INSERT INTO reviews " +
                "(accountID, parentReviewID, movieID, createdAt, rating, content) " +
                "VALUES (?, ?, ?, ?, ?, ?);";
        String lastIdSQL = "SELECT last_insert_rowid();";


        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(insertSQL);
             Statement stmt = conn.createStatement()) {

            pstmt.setLong(1, review.getAccountId());
            // review under a movie
            if(review.getParentReviewId() == null && review.getMovieId() != null && review.getRating() != null){
                pstmt.setNull(2, Types.INTEGER);
                pstmt.setLong(3, review.getMovieId());
                pstmt.setInt(5, review.getRating());
            }
            // review under other reviews (comments)
            else if(review.getParentReviewId() != null && review.getMovieId() == null && review.getRating() == null){
                pstmt.setLong(2, review.getParentReviewId());
                pstmt.setNull(3, Types.INTEGER);
                pstmt.setNull(5, Types.INTEGER);
            }
            // none of the above, means the review passed in is neither a movie review or review comment
            else{
                throw new PersistenceException("Failed to insert review: a review must either be a movie review or a comment on other reviews");
            }
            pstmt.setObject(4, SQLITE_FORMATTER.format(review.getCreatedAt()));
            pstmt.setString(6, review.getContent());
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.executeQuery(lastIdSQL)) {
                    if (rs.next()) {
                        generatedId = rs.getLong(1);
                    }
                }
            }


        } catch (SQLException e) {
            throw new PersistenceException("Failed to insert review: " + e.getMessage());
        }
        return generatedId;
    }

    @Override
    public List<ReviewDetails> getReviewsByMovieID(Long movieId, Long accountId) {
        List<ReviewDetails> reviews = new ArrayList<>();

        String selectSQL = "SELECT r.id, r.accountID, a.nickname, r.createdAt, r.updatedAt, r.rating, r.content, " +
                "COUNT(CASE WHEN l.likeType = 'LIKE' THEN 1 END) AS likeCount, " +
                "COUNT(CASE WHEN l.likeType = 'DISLIKE' THEN 1 END) AS dislikeCount, " +
                "MAX(CASE WHEN l.accountID = ? THEN l.likeType END) AS accountLike, " +
                "EXISTS (SELECT * FROM reviews c WHERE c.parentReviewID = r.id) AS hasComments " +
                "FROM reviews r " +
                "INNER JOIN accounts a ON r.accountID = a.id " +
                "LEFT JOIN likes l ON r.id = l.reviewID " +
                "WHERE r.movieID = ? " +
                "GROUP BY r.id, r.accountID, a.nickname, r.createdAt, r.updatedAt, r.rating, r.content;";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
            pstmt.setLong(1, accountId != null ? accountId : -1L);
            pstmt.setLong(2, movieId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("id");
                    long accountID = rs.getLong("accountID");
                    Instant createdAt = LocalDateTime.parse(rs.getString("createdAt"), SQLITE_FORMATTER).toInstant(ZoneOffset.UTC);
                    String updatedStr = rs.getString("updatedAt");
                    Instant updatedAt = (updatedStr != null)
                            ? LocalDateTime.parse(updatedStr, SQLITE_FORMATTER).toInstant(ZoneOffset.UTC)
                            : null;
                    int rating = rs.getInt("rating");
                    String content = rs.getString("content");
                    String nickname = rs.getString("nickname");
                    int likes = rs.getInt("likeCount");
                    int dislikes = rs.getInt("dislikeCount");
                    LikeType likeType = LikeType.fromString(rs.getString("accountLike"));
                    boolean hasComments = rs.getBoolean("hasComments");
                    ReviewDetails reviewDetails = new ReviewDetails(id, accountID, nickname, movieId,
                            createdAt, updatedAt, rating, content, likes, dislikes, likeType, hasComments);
                    reviews.add(reviewDetails);
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Failed to get reviews: " + e.getMessage());
        }

        return reviews;
    }

    @Override
    public List<ReviewDetails> getCommentsByReviewID(Long reviewID, Long accountId) {
        List<ReviewDetails> reviews = new ArrayList<>();

        String selectSQL =
                "SELECT r.id, r.accountID, a.nickname, r.createdAt, r.updatedAt, r.rating, r.content, " +
                        "COUNT(CASE WHEN l.likeType = 'LIKE' THEN 1 END) AS likeCount, " +
                        "COUNT(CASE WHEN l.likeType = 'DISLIKE' THEN 1 END) AS dislikeCount, " +
                        "MAX(CASE WHEN l.accountID = ? THEN l.likeType END) AS accountLike, " +
                        "EXISTS(SELECT * FROM reviews c WHERE c.parentReviewID = r.id) AS hasComments " +
                        "FROM reviews r " +
                        "INNER JOIN accounts a ON r.accountID = a.id " +
                        "LEFT JOIN likes l ON r.id = l.reviewID " +
                        "WHERE r.parentReviewID = ? " +
                        "GROUP BY r.id, r.accountID, a.nickname, r.createdAt, r.updatedAt, r.rating, r.content;";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
            pstmt.setLong(1, accountId != null ? accountId : -1L);
            pstmt.setLong(2, reviewID);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("id");
                    long accountID = rs.getLong("accountID");
                    Instant createdAt = LocalDateTime.parse(rs.getString("createdAt"), SQLITE_FORMATTER).toInstant(ZoneOffset.UTC);
                    String updatedStr = rs.getString("updatedAt");
                    Instant updatedAt = (updatedStr != null)
                            ? LocalDateTime.parse(updatedStr, SQLITE_FORMATTER).toInstant(ZoneOffset.UTC)
                            : null;
                    int rating = rs.getInt("rating");
                    String content = rs.getString("content");
                    String nickname = rs.getString("nickname");
                    int likes = rs.getInt("likeCount");
                    int dislikes = rs.getInt("dislikeCount");
                    LikeType likeType = LikeType.fromString(rs.getString("accountLike"));
                    boolean hasComments = rs.getBoolean("hasComments");
                    ReviewDetails reviewDetails = new ReviewDetails(id, accountID, nickname, null,
                            createdAt, updatedAt, rating, content, likes, dislikes, likeType, hasComments);
                    reviews.add(reviewDetails);

                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Failed to get reviews: " + e.getMessage());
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
            if(review.getRating() != null) {
                stmt.setInt(2, review.getRating());
            }
            else {
                stmt.setNull(1, Types.INTEGER);
            }
            stmt.setString(3, review.getContent());
            stmt.setLong(4, review.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Failed to update review: " + e.getMessage());
        }
    }

    @Override
    public void deleteReview(long reviewId){
        String sql = "DELETE FROM reviews WHERE id = ?";

        try(Connection connection = DriverManager.getConnection(DB_URL);
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setLong(1, reviewId);
            preparedStatement.executeUpdate();

        }catch (SQLException e){
            throw new PersistenceException("Failed to delete review: " + e.getMessage());
        }
    }

    @Override
    public Long getAuthorIdByReviewId(long reviewId){
        String sql = "SELECT accountID from reviews WHERE id = ?";
        Long result = null;

        try(Connection connection = DriverManager.getConnection(DB_URL);
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setLong(1, reviewId);
            ResultSet resultSet = preparedStatement.executeQuery();

            if(resultSet.next()){
                result = resultSet.getLong("accountID");
            }

        }catch (SQLException e){
            throw new PersistenceException("Failed to get author id: " + e.getMessage());
        }
        return result;
    }

    @Override
    public ReviewLike getLikesByReviewID(Long reviewID, Long accountId) {
        ReviewLike reviewLike = null;

        String selectSQL =
                "SELECT COUNT(CASE WHEN l.likeType = 'LIKE' THEN 1 END) AS likeCount, " +
                        "COUNT(CASE WHEN l.likeType = 'DISLIKE' THEN 1 END) AS dislikeCount, " +
                        "MAX(CASE WHEN l.accountID = ? THEN l.likeType END) AS accountLike " +
                        "FROM reviews r " +
                        "LEFT JOIN likes l ON r.id = l.reviewID " +
                        "WHERE r.id = ? " +
                        "GROUP BY r.id";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
            pstmt.setLong(1, accountId != null ? accountId : -1L);
            pstmt.setLong(2, reviewID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if(rs.next()){
                    int likes = rs.getInt("likeCount");
                    int dislikes = rs.getInt("dislikeCount");
                    LikeType likeType = LikeType.fromString(rs.getString("accountLike"));
                    reviewLike = new ReviewLike(likes, dislikes, likeType);
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Failed to get like counts: " + e.getMessage());
        }

        return reviewLike;
    }


    @Override
    public List<ReviewWithParent> getReviewsByAccountID(Long accountID) {
        List<ReviewWithParent> reviews = new ArrayList<>();

        String selectSQL = """
                SELECT
                    r.id AS reviewId,
                    r.accountID AS authorId,
                    r.movieID,
                    a.nickname AS authorNickname,
                    r.createdAt, r.updatedAt,
                    r.rating, r.content AS reviewContent,
                    COUNT(CASE WHEN l.likeType = 'LIKE' THEN 1 END) AS likeCount,
                    COUNT(CASE WHEN l.likeType = 'DISLIKE' THEN 1 END) AS dislikeCount,
                    MAX(CASE WHEN l.accountID = ? THEN l.likeType END) AS accountLike,
                    EXISTS(
                        SELECT *
                        FROM reviews c
                        WHERE c.parentReviewID = r.id
                    ) AS hasComments,
                    p.id AS parentReviewId,
                    p.accountID AS parentAuthorId,
                    pa.nickname AS parentAuthorName,
                    p.content AS parentContent
                FROM reviews r
                JOIN accounts a
                    ON r.accountID = a.id
                LEFT JOIN likes l
                    ON r.id = l.reviewID
                LEFT JOIN reviews p
                    ON r.parentReviewID = p.id
                LEFT JOIN accounts pa
                    ON p.accountID = pa.id
                WHERE r.accountID = ?
                GROUP BY
                    r.id, r.accountID, r.movieID, a.nickname, r.createdAt, r.updatedAt, r.rating, r.content,
                    p.id, p.accountID, pa.nickname, p.content
                ORDER BY r.createdAt DESC
                ;
                """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
            // first ? is for the user's own like, second ? is for posts the user wrote
            pstmt.setLong(1, accountID);
            pstmt.setLong(2, accountID);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {

                    long reviewId = rs.getLong("reviewId");
                    long authorId = rs.getLong("authorId");
                    String authorNickname = rs.getString("authorNickname");
                    Instant createdAt = LocalDateTime.parse(rs.getString("createdAt"), SQLITE_FORMATTER).toInstant(ZoneOffset.UTC);
                    String updatedStr = rs.getString("updatedAt");
                    Instant updatedAt = (updatedStr != null)
                            ? LocalDateTime.parse(updatedStr, SQLITE_FORMATTER).toInstant(ZoneOffset.UTC)
                            : null;
                    int rating = rs.getInt("rating");
                    String reviewContent = rs.getString("reviewContent");
                    int likes = rs.getInt("likeCount");
                    int dislikes = rs.getInt("dislikeCount");
                    LikeType likeType = LikeType.fromString(rs.getString("accountLike"));
                    boolean hasComments = rs.getBoolean("hasComments");

                    // replies have no movie, so movieID is null for them
                    Long movieId = rs.getObject("movieID") == null ? null : rs.getLong("movieID");

                    ReviewDetails reviewDetails = new ReviewDetails(reviewId, authorId, authorNickname, movieId,
                            createdAt, updatedAt, rating, reviewContent, likes, dislikes, likeType, hasComments);

                    // only replies have a parent, a review keeps this null
                    ParentReviewSummary parentReviewSummary = null;
                    if (rs.getObject("parentReviewId") != null) {
                        parentReviewSummary = new ParentReviewSummary(rs.getLong("parentReviewId"),
                                rs.getLong("parentAuthorId"), rs.getString("parentAuthorName"),
                                rs.getString("parentContent"));
                    }
                    reviews.add(new ReviewWithParent(reviewDetails, parentReviewSummary));
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Failed to get reviews: " + e.getMessage());
        }

        return reviews;
    }

    //Used for getting a comments parent review/comment
    @Override
    public ReviewDetails getReviewByID(Long reviewID, Long accountID) {
        ReviewDetails reviewDetails = null;

        String selectSQL =
                "SELECT r.id, r.accountID, r.movieID, a.nickname, r.createdAt, r.updatedAt, r.rating, r.content, " +
                        "COUNT(CASE WHEN l.likeType = 'LIKE' THEN 1 END) AS likeCount, " +
                        "COUNT(CASE WHEN l.likeType = 'DISLIKE' THEN 1 END) AS dislikeCount, " +
                        "MAX(CASE WHEN l.accountID = ? THEN l.likeType END) AS accountLike, " +
                        "EXISTS(SELECT * FROM reviews c WHERE r.id = c.parentReviewID) AS hasComments " +
                        "FROM reviews r " +
                        "INNER JOIN accounts a ON r.accountID = a.id " +
                        "LEFT JOIN likes l ON r.id = l.reviewID " +
                        "WHERE r.id = ?" +
                        "GROUP BY r.id, r.movieID, r.accountID, a.nickname, r.createdAt, r.updatedAt, r.rating, r.content;";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {
            pstmt.setLong(1, accountID != null ? accountID : -1L);
            pstmt.setLong(2, reviewID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if(rs.next()){
                    long authorId = rs.getLong("accountID");
                    long movieID = rs.getLong("movieID");
                    Instant createdAt = LocalDateTime.parse(rs.getString("createdAt"), SQLITE_FORMATTER).toInstant(ZoneOffset.UTC);
                    String updatedStr = rs.getString("updatedAt");
                    Instant updatedAt = (updatedStr != null)
                            ? LocalDateTime.parse(updatedStr, SQLITE_FORMATTER).toInstant(ZoneOffset.UTC)
                            : null;
                    int rating = rs.getInt("rating");
                    String content = rs.getString("content");
                    String nickname = rs.getString("nickname");
                    int likes = rs.getInt("likeCount");
                    int dislikes = rs.getInt("dislikeCount");
                    LikeType likeType = LikeType.fromString(rs.getString("accountLike"));
                    boolean hasComments = rs.getBoolean("hasComments");
                    reviewDetails = new ReviewDetails(reviewID, authorId, nickname, movieID,
                            createdAt, updatedAt, rating, content, likes, dislikes, likeType, hasComments);
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Failed to get review: " + e.getMessage());
        }
        return reviewDetails;
    }
}
