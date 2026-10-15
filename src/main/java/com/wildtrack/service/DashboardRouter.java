package com.wildtrack.service;

import com.wildtrack.model.User;

/** Decides which dashboard screen belongs to a user's role. */
public class DashboardRouter {

    public static String dashboardFxmlFor(User.Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required.");
        }
        return switch (role) {
            case EXPLORER -> "explorer-dashboard.fxml";
            case RESEARCHER -> "researcher-dashboard.fxml";
            case ADMIN -> "admin-dashboard.fxml";
            default -> throw new IllegalArgumentException("Unknown role: " + role);
        };
    }
}