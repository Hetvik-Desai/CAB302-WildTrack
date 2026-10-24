package com.wildtrack.controller;

import com.wildtrack.model.User;
import com.wildtrack.service.UserRoleProfileService;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Controller for the User Profile screen.
 * Shows the user's details and role information, and returns to the right dashboard.
 */
public class UserProfileController {

    // date format used in the database, and the format shown on screen.
    private static final DateTimeFormatter STORED_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    // FXML labels linked to the profile screen.
    @FXML private Label nameLabel;
    @FXML private Label fullNameValueLabel;
    @FXML private Label emailLabel;
    @FXML private Label passwordLabel;  // shows hidden dots, never the real password.
    @FXML private Label phoneLabel;
    @FXML private NavBarController navBarController;
    @FXML private Label roleNameLabel;
    @FXML private Label roleCardNameLabel;
    @FXML private Label roleDescriptionLabel;
    @FXML private Label roleCardIconLabel;
    @FXML private Label roleDetailsLabel;   // extra role info, hidden until the button is clicked.
    @FXML private Button roleDetailsButton;  // shows or hides roleDetailsLabel.
    @FXML private Label memberSinceLabel;
    @FXML private Label basedInLabel;
    @FXML private Label statusLabel;  // shows account status and error messages.

    // The logged-in user, and the service that gives the text for each role.
    private User currentUser;
    private final UserRoleProfileService roleProfileService = new UserRoleProfileService();

    /** saves the logged-in user and fills the screen with their details. Called by the dashboard. */
    public void setUser(User user) {
        this.currentUser = user;
        UserRoleProfileService.RolePresentation role = roleProfileService.profileFor(user.getRole());
        ProfileSummary summary = buildProfileSummary(user, role);

        nameLabel.setText(summary.fullName());
        fullNameValueLabel.setText(summary.fullName());
        emailLabel.setText(summary.email());
        passwordLabel.setText(summary.maskedPassword());
        phoneLabel.setText(summary.phone());

        // tell the nav bar who is logged in and which page this is.
        navBarController.setUser(user, "Profile");
        roleNameLabel.setText(role.label());
        roleCardNameLabel.setText(role.label());
        roleDescriptionLabel.setText(role.description());
        roleCardIconLabel.setText(role.icon());
        roleDetailsLabel.setText(role.details());
        roleDetailsLabel.setVisible(false);
        roleDetailsLabel.setManaged(false);
        roleDetailsButton.setText("View role details");
        memberSinceLabel.setText(summary.memberSince());
        basedInLabel.setText(summary.basedIn());
        statusLabel.setText(user.isActive() ? "Active account" : "Inactive account");
    }

    /** runs when the role details button is clicked: shows or hides the extra role info. */
    @FXML
    private void handleRoleDetailsToggle() {
        boolean showDetails = !roleDetailsLabel.isVisible();
        roleDetailsLabel.setVisible(showDetails);
        roleDetailsLabel.setManaged(showDetails);
        roleDetailsButton.setText(showDetails ? "Hide role details" : "View role details");
        roleDetailsButton.setAccessibleText(showDetails ? "Hide details about your account role" : "Show details about your account role");
    }

    /** Routes back to whichever dashboard the user came from, based on their role. */
    @FXML
    private void handleBack(ActionEvent event) {
        if (currentUser == null) {
            return;
        }

        String fxmlPath = dashboardPathFor(currentUser.getRole());
        if (fxmlPath == null) {
            statusLabel.setText("Unable to return to the dashboard.");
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
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack - " + currentUser.getRole().name());

        } catch (IOException e) {
            statusLabel.setText("Unable to return to the dashboard. Please try again later.");
        }
    }

    /** Returns the dashboard file for a role, or null if the role has no dashboard here. */
    static String dashboardPathFor(User.Role role) {
        if (role == User.Role.EXPLORER) {
            return "/com/wildtrack/fxml/explorer-dashboard.fxml";
        }
        if (role == User.Role.RESEARCHER) {
            return "/com/wildtrack/fxml/researcher-dashboard.fxml";
        }
        return null;
    }

    // Public version: gets the role text itself, then builds the summary (used by tests).
    static ProfileSummary buildProfileSummary(User user) {
        UserRoleProfileService.RolePresentation role = new UserRoleProfileService().profileFor(user.getRole());
        return buildProfileSummary(user, role);
    }

    // collects the values shown on the profile screen.
    private static ProfileSummary buildProfileSummary(User user, UserRoleProfileService.RolePresentation role) {
        return new ProfileSummary(
                user.getUsername(),
                user.getEmail(),
                "************",
                "+61 431 123 123",
                role.label(),
                role.description(),
                formatMemberSince(user.getCreatedAt()),
                "Australia"
        );
    }

    // converts the stored date to a nicer format.
    private static String formatMemberSince(String storedDate) {
        if (storedDate == null || storedDate.isBlank()) {
            return "Unknown";
        }

        try {
            return LocalDate.parse(storedDate, STORED_DATE).format(DISPLAY_DATE);
        } catch (DateTimeParseException ignored) {
            return storedDate;
        }
    }

    // holds the values shown on the profile screen.
    record ProfileSummary(
            String fullName,
            String email,
            String maskedPassword,
            String phone,
            String roleLabel,
            String roleDescription,
            String memberSince,
            String basedIn
    ) {
    }
}
