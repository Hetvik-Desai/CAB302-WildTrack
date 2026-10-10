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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Controller for the User Profile screen.
 */
public class UserProfileController {

    private static final DateTimeFormatter STORED_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    @FXML private Label nameLabel;
    @FXML private Label fullNameValueLabel;
    @FXML private Label emailLabel;
    @FXML private Label passwordLabel;
    @FXML private Label phoneLabel;
    @FXML private NavBarController navBarController;
    @FXML private Label roleNameLabel;
    @FXML private Label roleCardNameLabel;
    @FXML private Label roleDescriptionLabel;
    @FXML private Label memberSinceLabel;
    @FXML private Label basedInLabel;
    @FXML private Label statusLabel;

    private User currentUser;

    /** Called by whichever dashboard navigates here. */
    public void setUser(User user) {
        this.currentUser = user;
        ProfileSummary summary = buildProfileSummary(user);

        nameLabel.setText(summary.fullName());
        fullNameValueLabel.setText(summary.fullName());
        emailLabel.setText(summary.email());
        passwordLabel.setText(summary.maskedPassword());
        phoneLabel.setText(summary.phone());
        navBarController.setUser(user, "Profile");
        roleNameLabel.setText(summary.roleLabel());
        roleCardNameLabel.setText(summary.roleLabel());
        roleDescriptionLabel.setText(summary.roleDescription());
        memberSinceLabel.setText(summary.memberSince());
        basedInLabel.setText(summary.basedIn());
        statusLabel.setText(user.isActive() ? "Active account" : "Inactive account");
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
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - " + currentUser.getRole().name());

        } catch (IOException e) {
            statusLabel.setText("Unable to return to the dashboard. Please try again later.");
        }
    }

    static String dashboardPathFor(User.Role role) {
        if (role == User.Role.EXPLORER) {
            return "/com/wildtrack/fxml/explorer-dashboard.fxml";
        }
        if (role == User.Role.RESEARCHER) {
            return "/com/wildtrack/fxml/researcher-dashboard.fxml";
        }
        return null;
    }

    static ProfileSummary buildProfileSummary(User user) {
        String roleLabel = formatRole(user.getRole());
        return new ProfileSummary(
                user.getUsername(),
                user.getEmail(),
                "************",
                "+61 431 123 123",
                roleLabel,
                roleDescriptionFor(user.getRole()),
                formatMemberSince(user.getCreatedAt()),
                "Australia"
        );
    }

    private static String formatRole(User.Role role) {
        if (role == null) {
            return "User";
        }

        String lowerCaseRole = role.name().toLowerCase();
        return Character.toUpperCase(lowerCaseRole.charAt(0)) + lowerCaseRole.substring(1);
    }

    private static String roleDescriptionFor(User.Role role) {
        if (role == User.Role.RESEARCHER) {
            return "Analyse data, compare migration";
        }
        if (role == User.Role.EXPLORER) {
            return "Explore species, log sightings";
        }
        return "Manage users and species";
    }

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
