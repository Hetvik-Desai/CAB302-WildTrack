package com.wildtrack;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

//Application entry point: loads the FXML and shows the primary stage.
//Temporary: opens map.fxml directly for map development. Once Hetvik's
//auth work is done, this will open the login view and the map becomes
//a screen navigated to and not the startup screen.
public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
        getClass().getResource("/com/wildtrack/fxml/login.fxml")); //instead of map, entry point is now login-screen
        //Comment out the above line and uncomment the below line to access the map for now to see lines
        //getClass().getResource("/com/wildtrack/fxml/map.fxml"));
        stage.setScene(new Scene(loader.load(), 900, 600));
        stage.setTitle("WildTrack");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}