package com.example.sceneit.persistence.reals;

import android.content.Context;

import com.example.sceneit.business.domain.entities.UserQuestionnaire;
import com.example.sceneit.persistence.PersistenceException;
import com.example.sceneit.persistence.interfaces.UserQuestionnairePersistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

import static com.example.sceneit.persistence.reals.QuestionnaireEnum.*;

// Handles database operations for user questionnaires
public class UserQuestionnairePersistenceReal implements UserQuestionnairePersistence {

    private final String DB_URL;

    public UserQuestionnairePersistenceReal(Context context) {
        try {
            Class.forName("org.sqldroid.SQLDroidDriver");
        } catch (ClassNotFoundException e) {
            throw new PersistenceException("SQLDroid Driver registration failed: " + e.getMessage());
        }

        String dbPath = context.getDatabasePath("app.db").getAbsolutePath();
        this.DB_URL = "jdbc:sqldroid:" + dbPath;

        initializeTables();
    }

    // Creates questionnaire and preference tables
    private void initializeTables() {
        String createQuestionnaireTable =
                "CREATE TABLE IF NOT EXISTS user_questionnaires (" +
                "accountId INTEGER PRIMARY KEY, " +
                "FOREIGN KEY (accountId) REFERENCES accounts(id) ON DELETE CASCADE);";

        try (Connection conn = getConnection(); Statement statement = conn.createStatement()) {
            statement.execute(createQuestionnaireTable);
            // Creates table for each preference type
            for (QuestionnaireEnum type: QuestionnaireEnum.values()) {
                createPreferenceTable(statement, type);
            }

        } catch (SQLException e) {
            throw new PersistenceException("Database initialization error: " + e.getMessage());
        }
    }

    // Creates preference table w/ composite primary key
    private void createPreferenceTable(Statement statement, QuestionnaireEnum type) throws SQLException {
        String sql =
                "CREATE TABLE IF NOT EXISTS " + type.getTableName() + " (" +
                "accountId INTEGER NOT NULL, " +
                type.getColumnName() + " INTEGER NOT NULL, " +
                "PRIMARY KEY (accountId, " + type.getColumnName() + "), " +
                "FOREIGN KEY (accountId) REFERENCES user_questionnaires(accountId) ON DELETE CASCADE);";

        statement.execute(sql);
    }

    // Opens connection w/ foreign keys enabled
    private Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);

        try (Statement statement = conn.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON;");
        } catch (SQLException e) {
            conn.close();
            throw new PersistenceException("Failed to enable foreign keys: " + e.getMessage());
        }
        return conn;
    }

    // Saves a new questionnaire and all responses
    @Override
    public void saveQuestionnaire(UserQuestionnaire questionnaire) {
        String sql = "INSERT INTO user_questionnaires (accountId) VALUES (?);";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try {
                try (PreparedStatement prepStatement = conn.prepareStatement(sql)) {
                    prepStatement.setLong(1, questionnaire.getAccountId());
                    prepStatement.executeUpdate();
                }

                insertAllPreferences(conn, questionnaire);
                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                conn.setAutoCommit(true);
                throw new PersistenceException("Failed to save questionnaire: " + e.getMessage());
            }

            // Ends remaining transaction after commit
            conn.setAutoCommit(true);

        } catch (SQLException e) {
            throw new PersistenceException("Database transaction error: " + e.getMessage());
        }
    }

    // Gets questionnaire and responses associated w/ acc
    @Override
    public UserQuestionnaire getQuestionnaire(long accountId) {
        UserQuestionnaire questionnaire = null;

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Checks if acc has a questionnaire
                if (hasQuestionnaire(conn, accountId)) {
                    questionnaire = new UserQuestionnaire(
                            accountId,
                            getPreferences(conn, FAV_GENRES, accountId),
                            getPreferences(conn, FAV_ACTORS, accountId),
                            getPreferences(conn, FAV_DIRECTORS, accountId),
                            getPreferences(conn, FAV_MOVIES, accountId),
                            getPreferences(conn, DISLIKED_GENRES, accountId)
                    );
                }

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                conn.setAutoCommit(true);
                throw new PersistenceException("Failed to get questionnaire: " + e.getMessage());
            }

            // Ends remaining transaction after commit
            conn.setAutoCommit(true);

        } catch (SQLException e) {
            throw new PersistenceException("Database transaction error: " + e.getMessage());
        }

        return questionnaire;
    }

    // Replaces existing questionnaire responses
    @Override
    public void updateQuestionnaire(UserQuestionnaire questionnaire) {
        long accountId = questionnaire.getAccountId();

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try {
                // Checks if questionnaire exists
                if (!hasQuestionnaire(conn, accountId)) {
                    throw new PersistenceException("Questionnaire does not exist");
                }

                // Replaces old responses w/ updated ones
                deleteAllPreferences(conn, accountId);
                insertAllPreferences(conn, questionnaire);
                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                conn.setAutoCommit(true);
                throw new PersistenceException("Failed to update questionnaire: " + e.getMessage());
            }

            // Ends remaining transaction after commit
            conn.setAutoCommit(true);

        } catch (SQLException e) {
            throw new PersistenceException("Database transaction error: " + e.getMessage());
        }
    }

    // Deletes questionnaire and associated responses
    @Override
    public void deleteQuestionnaire(long accountId) {
        String sql = "DELETE FROM user_questionnaires WHERE accountId = ?;";

        try (Connection conn = getConnection();
             PreparedStatement prepStatement = conn.prepareStatement(sql)) {

            prepStatement.setLong(1, accountId);
            prepStatement.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Failed to delete questionnaire: " + e.getMessage());
        }
    }

    // Checks if acc has a questionnaire
    @Override
    public boolean hasQuestionnaire(long accountId) {
        try (Connection conn = getConnection()) {
            return hasQuestionnaire(conn, accountId);

        } catch (SQLException e) {
            throw new PersistenceException("Failed to check questionnaire: " + e.getMessage());
        }
    }

    // Checks questionnaire using existing connection
    private boolean hasQuestionnaire(Connection conn, long accountId) throws SQLException {
        String sql = "SELECT accountId FROM user_questionnaires WHERE accountId = ?;";

        try (PreparedStatement prepStatement = conn.prepareStatement(sql)) {
            prepStatement.setLong(1, accountId);

            try (ResultSet rs = prepStatement.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Inserts all questionnaire responses
    private void insertAllPreferences(Connection conn, UserQuestionnaire questionnaire) throws SQLException {
        long accountId = questionnaire.getAccountId();

        insertPreferences(conn, FAV_GENRES, accountId, questionnaire.getFavouriteGenreIds());
        insertPreferences(conn, FAV_ACTORS, accountId, questionnaire.getFavouriteActorIds());
        insertPreferences(conn, FAV_DIRECTORS, accountId, questionnaire.getFavouriteDirectorIds());
        insertPreferences(conn, FAV_MOVIES, accountId, questionnaire.getFavouriteMovieIds());
        insertPreferences(conn, DISLIKED_GENRES, accountId, questionnaire.getDislikedGenreIds());
    }

    // Inserts preference ids based on preference type
    private void insertPreferences(Connection conn, QuestionnaireEnum type, long accountId, List<Long> ids) throws SQLException {
        String sql = "INSERT INTO " + type.getTableName() +
                " (accountId, " + type.getColumnName() + ") VALUES (?, ?);";

        try (PreparedStatement prepStatement = conn.prepareStatement(sql)) {
            for (Long id: ids) {
                prepStatement.setLong(1, accountId);
                prepStatement.setLong(2, id);
                prepStatement.executeUpdate();
            }
        }
    }

    // Gets preference ids associated w/ acc
    private List<Long> getPreferences(Connection conn, QuestionnaireEnum type, long accountId) throws SQLException {
        List<Long> ids = new ArrayList<>();

        String sql = "SELECT " + type.getColumnName() +
                " FROM " + type.getTableName() +
                " WHERE accountId = ? ORDER BY " + type.getColumnName() + ";";

        try (PreparedStatement prepStatement = conn.prepareStatement(sql)) {
            prepStatement.setLong(1, accountId);

            try (ResultSet rs = prepStatement.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong(type.getColumnName()));
                }
            }
        }

        return ids;
    }

    // Removes all existing responses associated w/ acc
    private void deleteAllPreferences(Connection conn, long accountId) throws SQLException {
        for (QuestionnaireEnum type : QuestionnaireEnum.values()) {
            deletePreferences(conn, type, accountId);
        }
    }

    // Removes responses based on preference type
    private void deletePreferences(Connection conn, QuestionnaireEnum type, long accountId) throws SQLException {
        String sql = "DELETE FROM " + type.getTableName() + " WHERE accountId = ?;";

        try (PreparedStatement prepStatement = conn.prepareStatement(sql)) {
            prepStatement.setLong(1, accountId);
            prepStatement.executeUpdate();
        }
    }
}