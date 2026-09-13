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
 * Placeholder controller for the User Profile screen. Full design/build
 * is a later task - this just holds the logged-in user and routes the
 * Back button to the correct dashboard for their role.
 * Only Explorer and Researcher are handled here for now - Admin has no
 * design yet and isn't wired into this screen.
 */
public class UserProfileController {

    @FXML private Label welcomeLabel;

    private User currentUser;

    /** Called by whoever navigates here, so the welcome message and Back button have the right user. */
    public void setUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
    }

    /** Routes back to whichever dashboard the user came from, based on their role. */
    @FXML
    private void handleBack(ActionEvent event) {
        if (currentUser == null) {
            return;
        }

        String fxmlPath;
        switch (currentUser.getRole()) {
            case EXPLORER:
                fxmlPath = "/com/wildtrack/fxml/explorer-dashboard.fxml";
                break;
            case RESEARCHER:
                fxmlPath = "/com/wildtrack/fxml/researcher-dashboard.fxml";
                break;
            default:
                // Admin isn't wired in here yet - no design, no dashboard to return to.
                welcomeLabel.setText("Unable to return to the dashboard.");
                return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof ExplorerDashboardController c) {
                c.setUser(currentUser);
            } else if (controller instanceof ResearcherDashboardController c) {
                c.setUser(currentUser);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - " + currentUser.getRole().name());

        } catch (IOException e) {
            welcomeLabel.setText("Unable to return to the dashboard. Please try again later.");
        }
    }
}
