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
import com.wildtrack.service.AdminDashboardService;
import java.io.IOException;

/**
 * Controller for the Admin dashboard.
 */

public class AdminDashboardController {
    @FXML private Label welcomeLabel;
    @FXML private Label statusLabel;
    @FXML private Label usernameLabel;
    @FXML private Button userManagementButton;
    @FXML private Button speciesManagementButton;
    @FXML private Button contentManagementButton;

    private User currentUser;
    private final AdminDashboardService dashboardService = new AdminDashboardService();

    public void setUser(User user) {
        this.currentUser = user;
        usernameLabel.setText(user.getUsername());
        statusLabel.setText("");
        // The button should only be usable by an Admin. The check in the
        // handler below is still required because a disabled button alone
        // does not stop code from calling the handler directly.
        boolean admin = isAdmin();
        userManagementButton.setDisable(!admin);
        speciesManagementButton.setDisable(!admin);
        contentManagementButton.setDisable(!admin);
    }

    @FXML
    private void handleUserManagement(ActionEvent event) {
        // Check the logged-in user's role before the FXML is loaded. This
        // prevents Explorer and Researcher accounts from opening this screen.
        if (!isAdmin()) {
            statusLabel.setText(dashboardService.checkAccess(currentUser).message);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/wildtrack/fxml/UserManagementView.fxml"));
            Parent root = loader.load();

            UserManagementController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            navigateTo(event, root, "WildTrack - User Management");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to open user management. Please try again later.");
        }
    }

    /** Returns true only when the current session belongs to an Admin. */
    private boolean isAdmin() {
        return dashboardService.canAccess(currentUser);
    }

    @FXML
    private void handleSpeciesManagement(ActionEvent event) {
        if (!isAdmin()) {
            statusLabel.setText(dashboardService.checkAccess(currentUser).message);
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/species-management.fxml"));
            Parent root = loader.load();
            SpeciesManagementController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            navigateTo(event, root, "WildTrack - Species and Migration Management");
        } catch (IOException | SecurityException e) {
            welcomeLabel.setText("Unable to open species management. Please try again later.");
        }
    }

    @FXML
    private void handleContentManagement(ActionEvent event) {
        if (!isAdmin()) {
            statusLabel.setText(dashboardService.checkAccess(currentUser).message);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/wildtrack/fxml/content-moderation.fxml"));
            Parent root = loader.load();

            ContentModerationController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            navigateTo(event, root, "WildTrack - Content moderation");
        } catch (IOException | SecurityException e) {
            statusLabel.setText("Unable to open content moderation. Please try again later.");
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/wildtrack/fxml/login.fxml"));
            navigateTo(event, root, "WildTrack");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to log out. Please try again later.");
        }
    }

    private void navigateTo(ActionEvent event, Parent root, String title) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(root);
        stage.setTitle(title);
    }
}
