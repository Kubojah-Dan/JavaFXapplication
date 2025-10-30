package com.example.photovideosharingplatform.platform.controller;

import com.example.photovideosharingplatform.platform.model.Comment;
import com.example.photovideosharingplatform.platform.model.Post;
import com.example.photovideosharingplatform.platform.service.PostService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.io.ByteArrayInputStream;
import java.util.List;

public class PostItemController {

    @FXML
    private Label usernameLabel;
    @FXML
    private ImageView mediaView;
    @FXML
    private Button likeButton;
    @FXML
    private Label likeCountLabel; // Check fx:id in PostItem.fxml
    @FXML
    private Label captionLabel;
    @FXML
    private VBox commentsContainer; // Check fx:id in PostItem.fxml
    @FXML
    private TextField commentField;
    @FXML
    private Button postCommentButton;

    private Post post;
    private PostService postService;
    private int likeCount;
    private boolean isLikedByMe;

    public void setData(Post post, PostService postService) {
        this.post = post;
        this.postService = postService;
        this.likeCount = post.getLikeCount();
        this.isLikedByMe = postService.hasCurrentUserLikedPost(post.getPostId());

        // --- DEBUGGING ---
        // Check if the FXML elements are null
        if (likeCountLabel == null) {
            System.err.println("FATAL ERROR: likeCountLabel is NULL. FXML is not linked.");
        }
        if (commentsContainer == null) {
            System.err.println("FATAL ERROR: commentsContainer is NULL. FXML is not linked.");
        }
        // --- END DEBUGGING ---

        usernameLabel.setText(post.getUsername());
        captionLabel.setText(post.getCaption());

        // Set the like count and make it blue to be visible
        if (likeCountLabel != null) { // Only set if not null
            likeCountLabel.setText(likeCount + " likes");
            likeCountLabel.setTextFill(Color.BLUE);
            likeCountLabel.setStyle("-fx-font-weight: bold;");

        }

        loadMedia();
        updateLikeButtonState();
        loadComments();
    }

    private void loadMedia() {
        try {
            if (post.getMediaData() != null) {
                ByteArrayInputStream bis = new ByteArrayInputStream(post.getMediaData());
                Image image = new Image(bis);
                mediaView.setImage(image);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadComments() {
        commentsContainer.getChildren().clear();
        try {
            List<Comment> comments = postService.getCommentsForPost(post.getPostId());

            // --- FIX --- Add a placeholder if there are no comments
            if (comments.isEmpty()) {
                Label placeholder = new Label("No comments yet.");
                placeholder.setTextFill(Color.GRAY);
                commentsContainer.getChildren().add(placeholder);
            } else {
                for (Comment comment : comments) {
                    Label commentLabel = new Label(
                            comment.getUsername() + ": " + comment.getCommentText()
                    );
                    commentLabel.setWrapText(true);
                    // --- FIX --- Make comments green to be visible
                    commentLabel.setTextFill(Color.GREEN.darker());
                    commentsContainer.getChildren().add(commentLabel);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateLikeButtonState() {
        if (isLikedByMe) {
            likeButton.setText("Liked");
            // --- FIX --- Set liked button text to RED as requested
            likeButton.setStyle("-fx-font-weight: bold; -fx-text-fill: red;");
        } else {
            likeButton.setText("Like");
            likeButton.setStyle("-fx-font-weight: normal; -fx-text-fill: black;");
        }
    }

    @FXML
    private void handleLikeButtonAction(ActionEvent event) {
        try {
            isLikedByMe = postService.toggleLike(post.getPostId());
            if (isLikedByMe) {
                likeCount++;
            } else {
                likeCount--;
            }

            // --- FIX --- Ensure count label is updated and stays blue
            likeCountLabel.setText(likeCount + " likes");
            likeCountLabel.setTextFill(Color.BLUE);

            updateLikeButtonState();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handlePostCommentButtonAction(ActionEvent event) {
        String commentText = commentField.getText();
        if (commentText == null || commentText.trim().isEmpty()) {
            return;
        }

        try {
            postService.addComment(post.getPostId(), commentText);
            commentField.clear();
            loadComments(); // Reload comments to show the new one
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}