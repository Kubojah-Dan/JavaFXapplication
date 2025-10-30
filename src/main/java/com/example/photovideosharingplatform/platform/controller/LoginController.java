package com.example.photovideosharingplatform.platform.controller;

import com.example.photovideosharingplatform.platform.service.UserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;
    @FXML
    private Label errorLabel;
    @FXML
    private Hyperlink registerLink;

    private final UserService userService = new UserService();

    @FXML
    private void handleLoginButtonAction(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            errorLabel.setText("");
            userService.loginUser(username, password);
            System.out.println("Login Successful! User: " + username);

            Stage stage = (Stage) loginButton.getScene().getWindow();

            // --- UPDATED PATH ---
            Parent root = FXMLLoader.load(getClass().getResource(
                    "/com/example/photovideosharingplatform/platform/fxml/MainFeed.fxml"
            ));

            Scene scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.setTitle("Main Feed");
            stage.centerOnScreen();

        } catch (Exception e) {
            System.err.println("Login failed: " + e.getMessage());
            errorLabel.setText("Login failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleRegisterLinkAction(ActionEvent event) {
        try {
            Stage stage = (Stage) registerLink.getScene().getWindow();

            // --- UPDATED PATH (This fixes your current error) ---
            Parent root = FXMLLoader.load(getClass().getResource(
                    "/com/example/photovideosharingplatform/platform/fxml/Register.fxml"
            ));

            Scene scene = new Scene(root, 400, 500);
            stage.setScene(scene);
            stage.setTitle("Register New Account");

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Error: Could not load registration page.");
        }
    }
}