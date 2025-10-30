package com.example.photovideosharingplatform.platform.dao;

import com.example.photovideosharingplatform.platform.model.Story;
import com.example.photovideosharingplatform.platform.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class StoryDao {

    /**
     * Creates a new story, automatically setting its expiry time to 24 hours from now.
     * @param story The Story object (must have user_id and story_data).
     * @return The created Story object with its new ID and timestamps.
     */
    public Story createStory(Story story) {
        String sql = "INSERT INTO stories (user_id, story_data, expires_at) VALUES (?, ?, ?)";

        // Calculate expiry time (24 hours from now)
        Timestamp expiresAt = Timestamp.from(Instant.now().plus(24, ChronoUnit.HOURS));

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, story.getUserId());
            ps.setBytes(2, story.getStoryData());
            ps.setTimestamp(3, expiresAt);

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        story.setStoryId(rs.getInt(1));
                        story.setExpiresAt(expiresAt);
                        // The 'created_at' will be set by default in the DB
                        return story;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Gets all active (non-expired) stories.
     * @return A list of active Story objects.
     */
    public List<Story> getActiveStories() {
        List<Story> stories = new ArrayList<>();
        // 'NOW()' is a MySQL function that gets the current time
        String sql = "SELECT s.*, u.username " +
                "FROM stories s " +
                "JOIN users u ON s.user_id = u.user_id " +
                "WHERE s.expires_at > NOW() " +
                "ORDER BY s.created_at DESC";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Story story = mapResultSetToStory(rs);
                story.setUsername(rs.getString("username"));
                stories.add(story);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stories;
    }

    /**
     * Helper method to convert a ResultSet row into a Story object.
     */
    private Story mapResultSetToStory(ResultSet rs) throws SQLException {
        Story story = new Story();
        story.setStoryId(rs.getInt("story_id"));
        story.setUserId(rs.getInt("user_id"));
        story.setStoryData(rs.getBytes("story_data"));
        story.setCreatedAt(rs.getTimestamp("created_at"));
        story.setExpiresAt(rs.getTimestamp("expires_at"));
        return story;
    }
}