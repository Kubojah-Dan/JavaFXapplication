package com.example.photovideosharingplatform.platform.model;

import java.sql.Timestamp;
import java.util.Arrays;

public class Story {
    private int storyId;
    private int userId;
    private byte[] storyData;
    private Timestamp createdAt;
    private Timestamp expiresAt;

    // Optional: To display who posted the story
    private String username;

    // Constructors
    public Story() {}

    // Getters and Setters
    public int getStoryId() {
        return storyId;
    }

    public void setStoryId(int storyId) {
        this.storyId = storyId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public byte[] getStoryData() {
        return storyData;
    }

    public void setStoryData(byte[] storyData) {
        this.storyData = storyData;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Timestamp expiresAt) {
        this.expiresAt = expiresAt;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "Story{" +
                "storyId=" + storyId +
                ", userId=" + userId +
                ", expiresAt=" + expiresAt +
                '}';
    }
}