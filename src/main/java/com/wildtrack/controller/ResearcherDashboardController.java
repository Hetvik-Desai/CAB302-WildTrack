package com.wildtrack.controller;
import com.wildtrack.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Placeholder controller for the Researcher dashboard. Temporary
 * screen - will be replaced once the migration timeline (US-R09) and
 * pattern-change alerts (US-R10/US-R11) are built.
 */

public class ResearcherDashboardController {
    @FXML private Label welcomeLabel;

    public void setUser(User user) {
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
    }
}
