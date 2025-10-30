package com.example.photovideosharingplatform.platform;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    /**
     * The main entry point for all JavaFX applications.
     * @param primaryStage The primary stage (window) for this application.
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // 1. Load the FXML file for the login screen.
            // THIS IS THE CORRECTED PATH:
            Parent root = FXMLLoader.load(getClass().getResource(
                    "/com/example/photovideosharingplatform/platform/fxml/Login.fxml"
            ));

            // 2. Create a new scene with the loaded FXML root.
            Scene scene = new Scene(root, 400, 500); // Width=400, Height=500

            // 3. (Optional) Load a CSS stylesheet for the application.
            try {
                // THIS IS ALSO THE CORRECTED PATH:
                String css = getClass().getResource(
                        "/com/example/photovideosharingplatform/platform/css/styles.css"
                ).toExternalForm();
                scene.getStylesheets().add(css);
            } catch (Exception e) {
                System.out.println("Warning: Could not load styles.css. " + e.getMessage());
            }

            // 4. Set the title of the window.
            primaryStage.setTitle("Photo & Video Platform - Login");

            // 5. Set the scene on the stage.
            primaryStage.setScene(scene);

            // 6. Show the stage.
            primaryStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Fatal Error: Could not load Login.fxml. Make sure it's in the correct resources path.");
        } catch (NullPointerException e) {
            // This will catch the "Location is required" error and give a better message
            System.err.println("Fatal Error: FXML file not found.");
            System.err.println("Please check the path in Main.java (line 22) matches your FXML file location.");
            e.printStackTrace();
        }
    }

    /**
     * The main method, used to launch the JavaFX application.
     * @param args
     */
    public static void main(String[] args) {
        launch(args);
    }
}