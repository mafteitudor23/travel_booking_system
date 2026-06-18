package com.travelagency;

import com.travelagency.ui.LoginWindow;
import com.travelagency.ui.MainWindow;
import javafx.application.Application;
import javafx.stage.Stage;

public class  MainApp extends Application {

    @Override
    public void start(Stage stage) {
        new LoginWindow().start(stage);;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
