package com.wildtrack.controller;

import com.wildtrack.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Explorer dashboard (explorer-dashboard.fxml).
 * Sightings and Species Profile buttons are disabled placeholders until
 * M2 builds those screens (US-E04-E09).
 */
public class ExplorerDashboardController {

    @FXML private Label welcomeLabel;

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
    }

    @FXML
    private void handleUserProfile(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/user-profile.fxml"));
            Parent root = loader.load();

            UserProfileController controller = loader.getController();
            if (currentUser != null) {
                controller.setUser(currentUser);
            }

            navigateTo(event, root, "WildTrack - Profile");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to open your profile. Please try again later.");
        }
    }

    /**
     * Loads the map screen. Does NOT call setUser() on MapController since
     * its API isn't confirmed yet - check with M1 if the map needs the
     * logged-in user passed through.
     */
    @FXML
    private void handleMigrationMap(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/map.fxml"));
            Parent root = loader.load();

            MapController controller = loader.getController();
            if (currentUser != null) {
                controller.setUser(currentUser);
            }

            navigateTo(event, root, "WildTrack - Migration Map");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to open the map. Please try again later.");
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/login.fxml"));
            Parent root = loader.load();
            navigateTo(event, root, "WildTrack");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to log out. Please try again later.");
        }
    }

    private void navigateTo(ActionEvent event, Parent root, String title) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root, 900, 600));
        stage.setTitle(title);
    }
}