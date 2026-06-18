package com.travelagency.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginWindow {

    public void start(Stage stage) {
        stage.setTitle("Login");

        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Label feedbackLabel = new Label();

        Button loginBtn = new Button("Login");
        loginBtn.setOnAction(e -> {
            String user = usernameField.getText();
            String pass = passwordField.getText();

            // Simple dummy auth
            if ("admin".equals(user) && "admin".equals(pass)) {
                stage.close(); // close login window
                new MainWindow().start(new Stage()); // open main window
            } else {
                feedbackLabel.setText("Invalid username or password");
            }
        });

        root.getChildren().addAll(new Label("Username:"), usernameField,
                new Label("Password:"), passwordField,
                loginBtn, feedbackLabel);

        stage.setScene(new Scene(root, 300, 200));
        stage.show();
    }
}
