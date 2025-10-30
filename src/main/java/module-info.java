module com.example.photovideosharingplatform {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires jbcrypt;      // For password hashing
    requires mysql.connector.j;


    // --- Fix for Controllers and Models ---
    // This 'opens' your packages so JavaFX can access them
    opens com.example.photovideosharingplatform.platform.controller to javafx.fxml;
    opens com.example.photovideosharingplatform.platform.model to javafx.base;

    // --- FIX FOR YOUR ERROR ---
    // This 'exports' your main package so JavaFX can launch the app
    exports com.example.photovideosharingplatform.platform;
}

