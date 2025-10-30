package com.example.photovideosharingplatform.platform.controller;

import com.example.photovideosharingplatform.platform.service.UserService;
import com.example.photovideosharingplatform.platform.util.ValidationUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Button registerButton;
    @FXML
    private Hyperlink loginLink;
    @FXML
    private Label errorLabel;

    private final UserService userService = new UserService();

    @FXML
    private void handleRegisterButtonAction(ActionEvent event) {
        String username = usernameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        try {
            errorLabel.setText("");

            if (ValidationUtil.isStringEmpty(username) ||
                    ValidationUtil.isStringEmpty(email) ||
                    ValidationUtil.isStringEmpty(password)) {

                throw new Exception("All fields are required.");
            }

            if (!password.equals(confirmPassword)) {
                throw new Exception("Passwords do not match.");
            }

            userService.registerUser(username, email, password);

            showSuccessAlert();
            goToLoginScreen();

        } catch (Exception e) {
            System.err.println("Registration failed: " + e.getMessage());
            errorLabel.setText("Registration failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleLoginLinkAction(ActionEvent event) {
        try {
            goToLoginScreen();
        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Error: Could not load login page.");
        }
    }

    private void showSuccessAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Registration Successful");
        alert.setHeaderText("Account Created!");
        alert.setContentText("You can now log in with your new account.");
        alert.showAndWait();
    }

    private void goToLoginScreen() throws IOException {
        Stage stage = (Stage) loginLink.getScene().getWindow();

        // --- UPDATED PATH ---
        Parent root = FXMLLoader.load(getClass().getResource(
                "/com/example/photovideosharingplatform/platform/fxml/Login.fxml"
        ));
        Scene scene = new Scene(root, 400, 500);
        stage.setScene(scene);
        stage.setTitle("Photo & Video Platform - Login");
    }
}