package com.example.photovideosharingplatform.platform.controller;

import com.example.photovideosharingplatform.platform.model.Post;
import com.example.photovideosharingplatform.platform.service.PostService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class UploadController {

    @FXML
    private Button selectMediaButton;
    @FXML
    private Label selectedFileLabel;
    @FXML
    private ImageView mediaPreview;
    @FXML
    private TextArea captionTextArea;
    @FXML
    private Label errorLabel;
    @FXML
    private Button postButton;

    private File selectedFile;
    private PostService postService = new PostService();
    private Runnable onUploadCompleteListener; // Callback for MainFeedController

    /**
     * Sets a callback to be executed when an upload successfully completes.
     * @param listener A Runnable to execute.
     */
    public void setOnUploadCompleteListener(Runnable listener) {
        this.onUploadCompleteListener = listener;
    }

    /**
     * Handles the action of selecting a media file.
     */
    @FXML
    private void handleSelectMediaAction(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image or Video File");
        // Filter for common image and video formats
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
                new FileChooser.ExtensionFilter("Video Files", "*.mp4", "*.mov", "*.avi", "*.wmv", "*.flv"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        Stage stage = (Stage) selectMediaButton.getScene().getWindow();
        selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            selectedFileLabel.setText("Selected: " + selectedFile.getName());
            errorLabel.setText(""); // Clear previous errors

            // Try to show a preview if it's an image
            String fileName = selectedFile.getName().toLowerCase();
            if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") ||
                    fileName.endsWith(".png") || fileName.endsWith(".gif") || fileName.endsWith(".bmp")) {

                try {
                    Image image = new Image(selectedFile.toURI().toString());
                    mediaPreview.setImage(image);
                    mediaPreview.setManaged(true); // Ensure it takes up space
                    mediaPreview.setVisible(true);
                } catch (Exception e) {
                    mediaPreview.setImage(null);
                    mediaPreview.setManaged(false);
                    mediaPreview.setVisible(false);
                    System.err.println("Could not load image preview: " + e.getMessage());
                }
            } else {
                mediaPreview.setImage(null);
                mediaPreview.setManaged(false);
                mediaPreview.setVisible(false);
            }

        } else {
            selectedFileLabel.setText("No file selected");
            mediaPreview.setImage(null);
            mediaPreview.setManaged(false);
            mediaPreview.setVisible(false);
        }
    }

    /**
     * Handles the action of posting the media.
     */
    @FXML
    private void handlePostButtonAction(ActionEvent event) {
        errorLabel.setText(""); // Clear previous errors

        if (selectedFile == null) {
            errorLabel.setText("Please select a media file to upload.");
            return;
        }

        try {
            byte[] mediaData = Files.readAllBytes(selectedFile.toPath());
            String fileName = selectedFile.getName().toLowerCase();
            Post.MediaType mediaType;

            if (fileName.endsWith(".mp4") || fileName.endsWith(".mov") ||
                    fileName.endsWith(".avi") || fileName.endsWith(".wmv") || fileName.endsWith(".flv")) {
                mediaType = Post.MediaType.VIDEO;
            } else {
                // Default to PHOTO if not a recognized video type
                mediaType = Post.MediaType.PHOTO;
            }

            String caption = captionTextArea.getText();

            // Call the service to upload the post
            postService.uploadPost(mediaData, mediaType, caption);

            // Notify the main feed to refresh
            if (onUploadCompleteListener != null) {
                onUploadCompleteListener.run();
            }

            // Close the upload window
            Stage stage = (Stage) postButton.getScene().getWindow();
            stage.close();

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Error reading file: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Upload failed: " + e.getMessage());
        }
    }
}