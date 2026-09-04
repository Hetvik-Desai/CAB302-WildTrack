package com.wildtrack.controller;

import com.wildtrack.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Placeholder controller for the Explorer dashboard. This is a temporary
 * screen, so login has somewhere to route Explorers to -
 * M1/M2 will replace this with the real Explorer home screen (map,
 * species profiles, sightings) in later sprints.
 */

public class ExplorerDashboardController {
    @FXML private Label welcomeLabel;

    public void setUser(User user) {
        welcomeLabel.setText("Welcome, " +  user.getUsername() + "!");
    }
}

