package com.wildtrack.controller;

import com.wildtrack.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Controller for the Researcher dashboard (researcher-dashboard.fxml).
 * Sprint 2: added navigation to the migration timeline (US-R09).
 * Correlation tools and pattern-change alerts (US-R10/US-R11) will be done later.
 */
public class ResearcherDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button viewTimelineButton;

    // Stored so it can be passed along when navigating to the timeline screen, instead of looking the user up again.
    private User currentUser;

    /** Called by LoginController right after a successful login. */
    public void setUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
    }

    /** Runs when "View Migration Timeline" button is clicked - changes to the timeline screen. */
    @FXML
    private void handleViewTimeline() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/timeline.fxml"));
            Parent root = loader.load();

            // Pass the logged-in user through so the timeline's Back button, knows who to return to, without a new database lookup.
            TimelineController controller = loader.getController();
            if (currentUser != null) {
                controller.setUser(currentUser);
            }

            Stage stage = (Stage) viewTimelineButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - Migration Timeline");

        } catch (IOException e) {
            // US-S05: plain-English message instead of exposing the stack trace.
            welcomeLabel.setText("Unable to open the timeline. Please try again later.");
        }
    }
}