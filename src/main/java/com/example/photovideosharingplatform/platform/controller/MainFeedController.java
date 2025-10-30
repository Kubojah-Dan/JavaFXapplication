package com.example.photovideosharingplatform.platform.controller;

import com.example.photovideosharingplatform.platform.model.Post;
import com.example.photovideosharingplatform.platform.model.Story;
import com.example.photovideosharingplatform.platform.service.PostService;
import com.example.photovideosharingplatform.platform.service.StoryService;
import com.example.photovideosharingplatform.platform.service.UserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MainFeedController {

    @FXML
    private Button uploadButton;
    @FXML
    private Button logoutButton;
    @FXML
    private HBox storyContainer;
    @FXML
    private VBox feedContainer;

    private final UserService userService = new UserService();
    private final PostService postService = new PostService();
    private final StoryService storyService = new StoryService();

    @FXML
    public void initialize() {
        loadStories();
        loadFeed();
    }

    private void loadStories() {
        storyContainer.getChildren().clear();
        try {
            List<Story> stories = storyService.getActiveStories();
            for (Story story : stories) {
                VBox storyDisplay = new VBox(5);
                storyDisplay.setAlignment(javafx.geometry.Pos.CENTER);

                Circle storyCircle = new Circle(35);
                storyCircle.setStroke(Color.ORANGE);
                storyCircle.setStrokeWidth(3);
                storyCircle.setFill(Color.LIGHTGRAY);

                Label usernameLabel = new Label(story.getUsername());
                usernameLabel.setFont(new Font(12));

                storyDisplay.getChildren().addAll(storyCircle, usernameLabel);
                storyContainer.getChildren().add(storyDisplay);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadFeed() {
        feedContainer.getChildren().clear();
        try {
            List<Post> posts = postService.getTrendingFeed();

            for (Post post : posts) {
                // --- UPDATED PATH ---
                FXMLLoader loader = new FXMLLoader(getClass().getResource(
                        "/com/example/photovideosharingplatform/platform/fxml/PostItem.fxml"
                ));
                Parent postNode = loader.load();

                PostItemController postController = loader.getController();
                postController.setData(post, postService);
                feedContainer.getChildren().add(postNode);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogoutButtonAction(ActionEvent event) {
        userService.logout();
        try {
            Stage stage = (Stage) logoutButton.getScene().getWindow();

            // --- UPDATED PATH ---
            Parent root = FXMLLoader.load(getClass().getResource(
                    "/com/example/photovideosharingplatform/platform/fxml/Login.fxml"
            ));
            Scene scene = new Scene(root, 400, 500);
            stage.setScene(scene);
            stage.setTitle("Photo & Video Platform - Login");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUploadButtonAction(ActionEvent event) {
        try {
            // --- UPDATED PATH ---
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/example/photovideosharingplatform/platform/fxml/Upload.fxml"
            ));
            Parent root = loader.load();

            UploadController uploadController = loader.getController();
            Stage uploadStage = new Stage();
            uploadStage.setTitle("Upload New Post");
            uploadStage.setScene(new Scene(root, 400, 450));
            uploadStage.initModality(Modality.APPLICATION_MODAL);
            uploadStage.initOwner((Stage) uploadButton.getScene().getWindow());

            uploadController.setOnUploadCompleteListener(this::loadFeed);

            uploadStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}