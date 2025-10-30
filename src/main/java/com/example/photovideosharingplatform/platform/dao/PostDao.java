package com.example.photovideosharingplatform.platform.dao;

import com.example.photovideosharingplatform.platform.model.Post;
import com.example.photovideosharingplatform.platform.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PostDao {

    /**
     * Creates a new post in the database.
     * @param post The Post object to save.
     * @return The created Post object with its new post_id, or null on failure.
     */
    public Post createPost(Post post) {
        String sql = "INSERT INTO posts (user_id, media_type, media_data, caption) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, post.getUserId());
            ps.setString(2, post.getMediaType().name()); // .name() converts ENUM to String
            ps.setBytes(3, post.getMediaData());
            ps.setString(4, post.getCaption());

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        post.setPostId(rs.getInt(1));
                        return post;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Gets the "Explore Feed" - currently the 50 most recent posts from all users.
     * This query also joins with the users table to get the username
     * and gets the like count for each post.
     * @return A list of Post objects.
     */
    public List<Post> getTrendingFeed() {
        List<Post> feed = new ArrayList<>();
        // This is a more complex query to get all data needed for a feed
        String sql = "SELECT p.*, u.username, " +
                "(SELECT COUNT(*) FROM likes l WHERE l.post_id = p.post_id) AS like_count " +
                "FROM posts p " +
                "JOIN users u ON p.user_id = u.user_id " +
                "ORDER BY p.created_at DESC " +
                "LIMIT 50";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Post post = mapResultSetToPost(rs);
                post.setUsername(rs.getString("username"));
                post.setLikeCount(rs.getInt("like_count"));
                feed.add(post);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return feed;
    }

    /**
     * Deletes a post from the database.
     * @param postId The ID of the post to delete.
     * @return true if deletion was successful, false otherwise.
     */
    public boolean deletePost(int postId, int userId) {
        // We check for userId to make sure only the owner can delete their post
        String sql = "DELETE FROM posts WHERE post_id = ? AND user_id = ?";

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
     * Helper method to convert a ResultSet row into a Post object.
     */
    private Post mapResultSetToPost(ResultSet rs) throws SQLException {
        Post post = new Post();
        post.setPostId(rs.getInt("post_id"));
        post.setUserId(rs.getInt("user_id"));
        post.setMediaType(rs.getString("media_type")); // Uses the String overload we created
        post.setMediaData(rs.getBytes("media_data"));
        post.setCaption(rs.getString("caption"));
        post.setCreatedAt(rs.getTimestamp("created_at"));
        return post;
    }
}