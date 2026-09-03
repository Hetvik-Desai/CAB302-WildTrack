package com.wildtrack.controller;

import com.wildtrack.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ExplorerDashboardController {
    @FXML private Label welcomeLabel;

    public void setUser(User user) {
        welcomeLabel.setText("Welcome, " +  user.getUsername() + "!");
    }
}

