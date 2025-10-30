package com.example.photovideosharingplatform.platform.dao;

import com.example.photovideosharingplatform.platform.model.User;
import com.example.photovideosharingplatform.platform.util.DatabaseUtil;
import com.example.photovideosharingplatform.platform.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDao {

    /**
     * Creates a new user in the database.
     * @param user The User object (with username, email, and PLAINTEXT password)
     * @return The created User object with its new user_id, or null on failure.
     */
    public User registerUser(User user, String plainPassword) {
        String sql = "INSERT INTO users (username, email, password_hash, bio, profile_picture_url) VALUES (?, ?, ?, ?, ?)";

        // Hash the password before storing it
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, hashedPassword);
            ps.setString(4, user.getBio());
            ps.setString(5, user.getProfilePictureUrl());

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setUserId(rs.getInt(1));
                        user.setPasswordHash(hashedPassword); // Store the hash in the object
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            // e.g., duplicate username/email
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Finds a user by their username.
     * Used for login and for checking if a username is taken.
     * @param username The username to search for.
     * @return A User object if found, otherwise null.
     */
    public User findUserByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Finds a user by their user ID.
     * @param userId The ID to search for.
     * @return A User object if found, otherwise null.
     */
    public User findUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Helper method to convert a ResultSet row into a User object.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setBio(rs.getString("bio"));
        user.setProfilePictureUrl(rs.getString("profile_picture_url"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}