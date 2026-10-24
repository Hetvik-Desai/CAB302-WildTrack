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
 * Controller for Researcher dashboard.
 * Opens the other screens/features - user profile, migration timeline, researcher tools,
 * map, sightings, species profile and handles logout.
 */
public class ResearcherDashboardController {

    // FXML fields linked to the dashboard screen.
    @FXML private Label welcomeLabel;    // also used to show error messages.
    @FXML private Button viewTimelineButton;
    @FXML private Button researcherToolsButton;

    // The logged-in user, passed in from the login screen.
    private User currentUser;

    /** saves the logged-in user and shows a welcome message. */
    public void setUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
    }

    /** runs when the user profile is clicked - opens the profile screen. */
    @FXML
    private void handleUserProfile(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/user-profile.fxml"));
            Parent root = loader.load();

            UserProfileController controller = loader.getController();
            if (currentUser != null) {
                controller.setUser(currentUser);
            }

            //switch to profile screen
            navigateTo(event, root, "WildTrack - Profile");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to open your profile. Please try again later.");
        }
    }

    /** runs when the migration map is clicked - opens the map screen. */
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

    /** runs when the migration timeline is clicked - opens the timeline screen. */
    @FXML
    private void handleViewTimeline() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/Timeline.fxml"));
            Parent root = loader.load();

            TimelineController controller = loader.getController();
            if (currentUser != null) {
                controller.setUser(currentUser);
            }

            // gets the window from the button and swap in the timeline screen.
            Stage stage = (Stage) viewTimelineButton.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack - Migration Timeline");

        } catch (IOException e) {
            welcomeLabel.setText("Unable to open the timeline. Please try again later.");
        }
    }

    /** runs when the researcher tools is clicked - opens the researcher tools screen. */
    @FXML
    private void handleResearcherTools() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/researcher-tools.fxml"));
            Parent root = loader.load();

            ResearcherToolsController controller = loader.getController();
            if (currentUser != null) {
                controller.setCurrentUser(currentUser);
            }

            // passes the user to the tools screen.
            Stage stage = (Stage) researcherToolsButton.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack - Researcher Tools");

        } catch (IOException e) {
            welcomeLabel.setText("Unable to open researcher tools. Please try again later.");
        }
    }

    /** runs when sightings is clicked - opens the sightings page. */
    @FXML
    private void handleSightings(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/Sightings.fxml"));
            Parent root = loader.load();

            SightingsController controller = loader.getController();

            //creates the servicee that gets the sightings data from the database.
            SightingService sightingService = new SightingService(new SqliteSightingDAO(DatabaseConnection.getInstance()));
            controller.init(sightingService, currentUser);

            navigateTo(event, root, "WildTrack - Sightings");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to open sightings. Please try again later.");
        }
    }

    /** runs when species profile is clicked - opens the species selection screen. */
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

    /** runs when the logout icon is clicked - returns to the login screen. */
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

    /** shared helper - swaps the current scene for a newly loaded one and updates the window title. */
    private void navigateTo(ActionEvent event, Parent root, String title) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(root);
        stage.setTitle(title);
    }
}