package com.example.photovideosharingplatform.platform.dao;

import com.example.photovideosharingplatform.platform.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LikeDao {

    /**
     * Adds a like to a post.
     * @param postId The post being liked.
     * @param userId The user who is liking the post.
     * @return true if the like was added, false if it already existed or an error occurred.
     */
    public boolean addLike(int postId, int userId) {
        // We use INSERT IGNORE to prevent errors if the user already liked the post
        // (due to the UNIQUE KEY on post_id, user_id)
        String sql = "INSERT IGNORE INTO likes (post_id, user_id) VALUES (?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0; // Returns true only if a new row was inserted

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Removes a like from a post.
     * @param postId The post being unliked.
     * @param userId The user who is unliking the post.
     * @return true if the like was removed, false otherwise.
     */
    public boolean removeLike(int postId, int userId) {
        String sql = "DELETE FROM likes WHERE post_id = ? AND user_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Checks if a specific user has already liked a specific post.
     * @param postId The post to check.
     * @param userId The user to check.
     * @return true if the user has liked the post, false otherwise.
     */
    public boolean hasUserLikedPost(int postId, int userId) {
        String sql = "SELECT 1 FROM likes WHERE post_id = ? AND user_id = ? LIMIT 1";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if a record was found
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}