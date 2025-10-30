package com.example.photovideosharingplatform.platform.service;

import com.example.photovideosharingplatform.platform.model.User;
import com.example.photovideosharingplatform.platform.dao.CommentDao;
import com.example.photovideosharingplatform.platform.dao.LikeDao;
import com.example.photovideosharingplatform.platform.dao.PostDao;
import com.example.photovideosharingplatform.platform.model.Comment;
import com.example.photovideosharingplatform.platform.model.Post;
import com.example.photovideosharingplatform.platform.util.SessionManager;
import com.example.photovideosharingplatform.platform.util.ValidationUtil;

import java.util.List;

/**
 * Service class for post-related business logic (upload, feed, likes, comments).
 */
public class PostService {

    private final PostDao postDao;
    private final LikeDao likeDao;
    private final CommentDao commentDao;

    public PostService() {
        this.postDao = new PostDao();
        this.likeDao = new LikeDao();
        this.commentDao = new CommentDao();
    }

    /**
     * Creates a new post.
     * @param mediaData The byte[] of the image or video.
     * @param mediaType The type (PHOTO or VIDEO).
     * @param caption The user's caption.
     * @return The created Post object.
     * @throws Exception if validation fails or user is not logged in.
     */
    public Post uploadPost(byte[] mediaData, Post.MediaType mediaType, String caption) throws Exception {
        if (!SessionManager.isLoggedIn()) {
            throw new Exception("You must be logged in to post.");
        }
        if (mediaData == null || mediaData.length == 0) {
            throw new Exception("Media file cannot be empty.");
        }

        User currentUser = SessionManager.getCurrentUser();

        Post newPost = new Post();
        newPost.setUserId(currentUser.getUserId());
        newPost.setMediaData(mediaData);
        newPost.setMediaType(mediaType);
        newPost.setCaption(caption);

        Post createdPost = postDao.createPost(newPost);
        if (createdPost == null) {
            throw new Exception("Failed to create post.");
        }
        return createdPost;
    }

    /**
     * Deletes a post, but only if the logged-in user is the owner.
     * @param postId The ID of the post to delete.
     * @return true if successful.
     * @throws Exception if user is not logged in or not the owner.
     */
    public boolean deletePost(int postId) throws Exception {
        if (!SessionManager.isLoggedIn()) {
            throw new Exception("You must be logged in to delete posts.");
        }
        // The DAO layer handles the check: deletePost(postId, userId)
        return postDao.deletePost(postId, SessionManager.getCurrentUser().getUserId());
    }

    /**
     * Gets the main "trending" feed.
     * @return A list of Post objects.
     */
    public List<Post> getTrendingFeed() {
        return postDao.getTrendingFeed();
    }

    // --- Like/Unlike Logic ---

    /**
     * Toggles a like on a post for the current user.
     * If not liked, it adds a like. If already liked, it removes the like.
     * @param postId The ID of the post to like/unlike.
     * @return true if the post is now "liked", false if it is "unliked".
     * @throws Exception if user is not logged in.
     */
    public boolean toggleLike(int postId) throws Exception {
        if (!SessionManager.isLoggedIn()) {
            throw new Exception("You must be logged in to like posts.");
        }
        int userId = SessionManager.getCurrentUser().getUserId();

        if (likeDao.hasUserLikedPost(postId, userId)) {
            // User has liked it, so remove the like
            likeDao.removeLike(postId, userId);
            return false;
        } else {
            // User has not liked it, so add the like
            likeDao.addLike(postId, userId);
            return true;
        }
    }

    /**
     * Checks if the current user has liked a specific post.
     * @param postId The post to check.
     * @return true if the current user has liked it.
     */
    public boolean hasCurrentUserLikedPost(int postId) {
        if (!SessionManager.isLoggedIn()) {
            return false;
        }
        return likeDao.hasUserLikedPost(postId, SessionManager.getCurrentUser().getUserId());
    }

    // --- Comment Logic ---

    /**
     * Adds a comment to a post.
     * @param postId The ID of the post.
     * @param commentText The text of the comment.
     * @return true if the comment was added.
     ** @throws Exception if comment is empty or user is not logged in.
     */
    public boolean addComment(int postId, String commentText) throws Exception {
        if (!SessionManager.isLoggedIn()) {
            throw new Exception("You must be logged in to comment.");
        }
        if (ValidationUtil.isStringEmpty(commentText)) {
            throw new Exception("Comment cannot be empty.");
        }

        Comment newComment = new Comment();
        newComment.setPostId(postId);
        newComment.setUserId(SessionManager.getCurrentUser().getUserId());
        newComment.setCommentText(commentText);

        return commentDao.addComment(newComment);
    }

    /**
     * Gets all comments for a specific post.
     * @param postId The ID of the post.
     * @return A list of Comment objects.
     */
    public List<Comment> getCommentsForPost(int postId) {
        return commentDao.getCommentsForPost(postId);
    }
}