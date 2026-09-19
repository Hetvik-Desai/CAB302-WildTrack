package com.wildtrack.controller;

import com.wildtrack.dao.SqliteSpeciesDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.User;

import com.wildtrack.dao.SqliteSightingDAO;
import com.wildtrack.service.SightingService;

import com.wildtrack.service.SpeciesService;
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
 * Researchers have all Explorer features (profile, map) plus Migration Timeline (US-R09).
 * Pattern-change alerts (US-R10/US-R11) are implemented.
 */
public class ResearcherDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button viewTimelineButton;
    @FXML private Button researcherToolsButton;

    private User currentUser;

    public void setUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
    }

    /** Runs when "User Profile" is clicked - opens the placeholder profile screen. */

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

    /** Runs when "Migration Map" is clicked - passes the logged-in user through so
     *  the map's Back button knows which dashboard to return to. */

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

    /** Runs when "Migration Timeline" is clicked - changes to the timeline screen (US-R09). */

    @FXML
    private void handleViewTimeline() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/Timeline.fxml"));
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

    /** Runs when "Migration Timeline" is clicked - changes to the timeline screen (US-R09). */

    @FXML
    private void handleResearcherTools() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/researcher-tools.fxml"));
            Parent root = loader.load();

            ResearcherToolsController controller = loader.getController();
            if (currentUser != null) {
                controller.setCurrentUser(currentUser);
            }

            Stage stage = (Stage) researcherToolsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - Researcher Tools");

        } catch (IOException e) {
            welcomeLabel.setText("Unable to open researcher tools. Please try again later.");
        }
    }

    /** Runs when "Sightings" is clicked - opens the sightings page. */
    @FXML
    private void handleSightings(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/Sightings.fxml"));
            Parent root = loader.load();

            SightingsController controller = loader.getController();
            SightingService sightingService = new SightingService(new SqliteSightingDAO(DatabaseConnection.getInstance()));
            controller.init(sightingService, currentUser);

            navigateTo(event, root, "WildTrack - Sightings");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to open sightings. Please try again later.");
        }
    }

    /** Runs when "Species Profile" is clicked - opens the species selection screen. */
    @FXML
    private void handleSpeciesProfile(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/species-list-view.fxml"));
            Parent root = loader.load();

            SpeciesListController controller = loader.getController();
            SpeciesService speciesService = new SpeciesService(new SqliteSpeciesDAO(DatabaseConnection.getInstance()));
            controller.init(speciesService, currentUser);

            navigateTo(event, root, "WildTrack - Species Selection");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to open species selection. Please try again later.");
        }
    }

    /** Runs when the logout icon is clicked - returns to the login screen. */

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

    /** Shared helper - swaps the current scene for a newly loaded one and updates the window title. */
    private void navigateTo(ActionEvent event, Parent root, String title) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root, 900, 600));
        stage.setTitle(title);
    }
}