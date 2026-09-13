package com.wildtrack.controller;

import com.wildtrack.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Researcher dashboard (researcher-dashboard.fxml).
 * Migration Timeline is fully wired (US-R09). Researchers also have
 * access to the Migration Map. Correlation tools and pattern-change
 * alerts (US-R10/US-R11) will be done later.
 */
public class ResearcherDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button viewTimelineButton;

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
    private void handleViewTimeline() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/timeline.fxml"));
            Parent root = loader.load();

            TimelineController controller = loader.getController();
            if (currentUser != null) {
                controller.setUser(currentUser);
            }

            Stage stage = (Stage) viewTimelineButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - Migration Timeline");

        } catch (IOException e) {
            welcomeLabel.setText("Unable to open the timeline. Please try again later.");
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

    // =====================================================================
    // Navigation helper
    // =====================================================================

    private void navigateTo(ActionEvent event, Parent root, String title) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root, 900, 600));
        stage.setTitle(title);
    }
}