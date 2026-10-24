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
 * Controller for the Admin dashboard screen (US-A01).
 *
 * This class only handles UI events (button clicks and screen navigation).
 * The decision about who is allowed in is delegated to
 * {@link AdminDashboardService}, which follows our Controller -> Service flow
 * so that no business rules live in the controller.
 *
 * The dashboard links to three areas: user management, species/migration
 * management and content moderation. Each destination screen receives the
 * current user so it can run its own role checks as well.
 */

public class AdminDashboardController {
    // --- FXML-injected UI elements (fx:id values must match the FXML file) ---
    @FXML private Label welcomeLabel;
    @FXML private Label statusLabel;
    @FXML private Label usernameLabel;
    @FXML private Button userManagementButton;
    @FXML private Button speciesManagementButton;
    @FXML private Button contentManagementButton;

    /** The user logged in for this session. Set by the previous screen via setUser(). */
    private User currentUser;

    /** Service that holds the Admin access rules, kept out of the controller for testability. */
    private final AdminDashboardService dashboardService = new AdminDashboardService();

    /**
     * Receives the logged-in user from the screen that opened the dashboard
     * (JavaFX does not pass constructor arguments to FXML controllers, so the
     * session user is handed over through this method after loading).
     * Also configures which buttons are usable for this user.
     *
     * @param user the authenticated user for this session
     */
    public void setUser(User user) {
        this.currentUser = user;
        usernameLabel.setText(user.getUsername());
        statusLabel.setText("");
        // The buttons should only be usable by an Admin. The check in each
        // handler below is still required because a disabled button alone
        // does not stop code from calling the handler directly.
        boolean admin = isAdmin();
        userManagementButton.setDisable(!admin);
        speciesManagementButton.setDisable(!admin);
        contentManagementButton.setDisable(!admin);
    }

    /**
     * Opens the User Management screen (US-A06, US-A07).
     * The role check happens first so the FXML is never loaded for a
     * non-Admin, and the user is told why access was refused.
     */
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

            // Pass the session user on so the next screen can enforce its own checks.
            UserManagementController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            navigateTo(event, root, "WildTrack - User Management");
        } catch (IOException e) {
            // US-S05: show a plain-language message instead of the technical exception.
            welcomeLabel.setText("Unable to open user management. Please try again later.");
        }
    }

    /**
     * Returns true only when the current session belongs to an active Admin.
     * A null user (not logged in) is treated as not an Admin by the service.
     */
    private boolean isAdmin() {
        return dashboardService.canAccess(currentUser);
    }

    /**
     * Opens the Species and Migration Management screen (US-A02 to US-A05).
     * Uses the same guard-then-load pattern as the other dashboard handlers.
     */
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
            // SecurityException is caught as well so a failed permission check
            // shows a friendly message rather than crashing the dashboard.
            welcomeLabel.setText("Unable to open species management. Please try again later.");
        }
    }

    /**
     * Opens the Content Moderation screen where Admins review sightings and
     * reported content (US-A08 to US-A10).
     */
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

    /**
     * Logs the user out by returning to the login screen (US-S03).
     * No role check is needed here because any logged-in user may log out.
     */
    @FXML
    private void handleLogout(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/wildtrack/fxml/login.fxml"));
            navigateTo(event, root, "WildTrack");
        } catch (IOException e) {
            welcomeLabel.setText("Unable to log out. Please try again later.");
        }
    }

    /**
     * Swaps the root of the current scene instead of opening a new window, so
     * the application keeps a single window as the user moves between screens.
     *
     * @param event the button click, used to find the window that owns it
     * @param root  the loaded screen to display
     * @param title the new window title
     */
    private void navigateTo(ActionEvent event, Parent root, String title) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.getScene().setRoot(root);
        stage.setTitle(title);
    }
}