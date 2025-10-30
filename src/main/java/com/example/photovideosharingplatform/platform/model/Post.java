package com.example.photovideosharingplatform.platform.model;

import java.sql.Timestamp;
// We use byte[] to handle BLOB data from JDBC
import java.util.Arrays;

public class Post {

    // Enum to define the media type, matching the SQL ENUM
    public enum MediaType {
        PHOTO, VIDEO
    }

    private int postId;
    private int userId;
    private MediaType mediaType;
    private byte[] mediaData; // Holds the photo/video data
    private String caption;
    private Timestamp createdAt;

    // We can also add fields that don't exist in the DB but are useful
    // for the application, like the username of the poster.
    private String username; // To display who posted it
    private int likeCount;   // To display the number of likes

    // Constructors
    public Post() {}

    // Getters and Setters
    public int getPostId() {
        return postId;
    }

    public void setPostId(int postId) {
        this.postId = postId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }

    // Overload for setting media type from a String (useful with JDBC)
    public void setMediaType(String mediaTypeString) {
        this.mediaType = MediaType.valueOf(mediaTypeString.toUpperCase());
    }

    public byte[] getMediaData() {
        return mediaData;
    }

    public void setMediaData(byte[] mediaData) {
        this.mediaData = mediaData;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    // Getters/Setters for derived data
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    @Override
    public String toString() {
        return "Post{" +
                "postId=" + postId +
                ", userId=" + userId +
                ", mediaType=" + mediaType +
                ", caption='" + caption + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}