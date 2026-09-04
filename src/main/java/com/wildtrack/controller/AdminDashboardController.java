package com.wildtrack.controller;
import com.wildtrack.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Placeholder controller for the Admin dashboard. Temporary
 * screen - M5 will replace this with the real admin dashboard once
 * species/user/content management (US-A01, US-A08-US-A10) is built.
 */

public class AdminDashboardController {
    @FXML private Label welcomeLabel;

    public void setUser(User user) {
        welcomeLabel.setText("Welcome, " + user.getUsername() + "!");
    }
}
