package com.example.sceneit.persistence;

import android.content.Context;

import com.example.sceneit.business.domain.entities.Account;
import com.example.sceneit.persistence.interfaces.AccountPersistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AccountPersistenceReal implements AccountPersistence {
    private final String DB_URL;
    public AccountPersistenceReal(Context context) {
        try {
            Class.forName("org.sqldroid.SQLDroidDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLDroid Driver registration failed: " + e.getMessage());
            // Replace with telling user the error
        }

        String dbPath = context.getDatabasePath("account.db").getAbsolutePath();
        this.DB_URL = "jdbc:sqldroid:" + dbPath;
        String createAccountTable = "CREATE TABLE IF NOT EXISTS accounts (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL UNIQUE, nickname TEXT NOT NULL, passwordHash TEXT NOT NULL); ";
        try (Connection conn = DriverManager.getConnection(DB_URL);
            Statement stmt = conn.createStatement()) {
            stmt.execute(createAccountTable);
        }
        catch(SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
            // replace with error that user can see
        }
    }


    @Override
    public Long insert(Account newAccount) {
        long generatedId = -1L;
        String insertSQL = "INSERT INTO accounts (username, nickname, passwordHash) VALUES (?, ?, ?);";
        String lastIdSQL = "SELECT last_insert_rowid();";

        try (Connection conn = DriverManager.getConnection(DB_URL);
            PreparedStatement pstmt = conn.prepareStatement(insertSQL);
             Statement stmt = conn.createStatement()) {

            pstmt.setString(1, newAccount.getUsername());
            pstmt.setString(2, newAccount.getNickname());
            pstmt.setString(3, newAccount.getPasswordHash());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = stmt.executeQuery(lastIdSQL)) {
                    if (rs.next()) {
                        generatedId = rs.getLong(1);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Failed to insert account: " + e.getMessage());
            // Should be seen by user
        }
        new Account(generatedId, newAccount.getUsername(), newAccount.getNickname(), newAccount.getPasswordHash());
        return generatedId;
    }

    @Override
    public Account findByUsername(String username) {
        Account account = null;
        String selectSQL = "SELECT id, nickname, passwordHash FROM accounts WHERE username = ?;";

        try (Connection conn = DriverManager.getConnection(DB_URL);
            PreparedStatement pstmt = conn.prepareStatement(selectSQL)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // 3. Map the database columns to a new Account object instance
                    account = new Account(rs.getLong("id"), username,
                            rs.getString("nickname"), rs.getString("passwordHash"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Failed to get account: " + e.getMessage());
            // Should be seen by user
        }
        return account;
    }
}
