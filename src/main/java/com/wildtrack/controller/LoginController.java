package com.wildtrack.controller;

import com.wildtrack.dao.DataAccessException;
import com.wildtrack.dao.SqliteUserDAO;
import com.wildtrack.dao.UserDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller for the login screen (login.fxml).
 * Handles US-S01 (authenticate a user against the users table) and
 * US-S02/US-S03 (send each role to its own dashboard after a successful login).
 */
public class LoginController {

    // =====================================================================
    // FXML-injected fields
    // =====================================================================

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private NavBarController navBarController;

    // Not final - tests swap this out for a fake via setUserDAO()
    // so they don't have to hit the real SQLite database.
    private UserDAO userDAO = new SqliteUserDAO(DatabaseConnection.getInstance());

    /** Package-private on purpose - only LoginControllerTest needs this. */
    void setUserDAO(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /** Runs once after login.fxml loads: the shared nav bar shows its guest (not logged in) state. */
    @FXML
    private void initialize() {
        navBarController.showGuest();
    }

    // =====================================================================
    // Authentication result types
    // =====================================================================

    /** The various ways a login attempt can end, success or otherwise. */
    enum AuthOutcome {
        SUCCESS, EMPTY_FIELDS, NOT_FOUND, INACTIVE, WRONG_PASSWORD, DB_ERROR
    }

    /** Pairs an outcome with the matched user (null unless a row was found). */
    static class AuthResult {
        final AuthOutcome outcome;
        final User user;

        AuthResult(AuthOutcome outcome, User user) {
            this.outcome = outcome;
            this.user = user;
        }
    }

    // =====================================================================
    // Event Handlers
    // =====================================================================

    /**
     * Runs when the user clicks "Log in". Delegates the actual decision to
     * authenticate(), then updates the UI based on the result.
     */
    @FXML
    private void handleLogin() {
        errorLabel.setText("");

        AuthResult result = authenticate(emailField.getText(), passwordField.getText());

        switch (result.outcome) {
            case EMPTY_FIELDS:
                errorLabel.setText("Please enter a valid email and password");
                break;
            case DB_ERROR:
                errorLabel.setText("Unable to reach database. Please try again later.");
                break;
            // Same message for both - telling someone "email not found" vs
            // "wrong password" separately would let someone know which emails
            // are actually registered.
            case NOT_FOUND:
            case WRONG_PASSWORD:
                errorLabel.setText("Incorrect email or password");
                break;
            case INACTIVE:
                errorLabel.setText("This account has been deactivated.");
                break;
            case SUCCESS:
                navigateToDashboard(result.user);
                break;
        }
    }

    // =====================================================================
    // Authentication logic
    // =====================================================================

    /**
     * Checks the given email/password against the users table. Deliberately
     * has no dependency on @FXML fields so it can be exercised directly by
     * LoginControllerTest with a fake UserDAO instead of the real database.
     */
    AuthResult authenticate(String email, String password) {
        String cleanEmail = email == null ? "" : email.trim();
        String cleanPassword = password == null ? "" : password;

        if (cleanEmail.isEmpty() || cleanPassword.isEmpty()) {
            return new AuthResult(AuthOutcome.EMPTY_FIELDS, null);
        }

        Optional<User> maybeUser;
        try {
            maybeUser = userDAO.findByEmail(cleanEmail);
        } catch (DataAccessException e) {
            return new AuthResult(AuthOutcome.DB_ERROR, null);
        }

        if (maybeUser.isEmpty()) {
            return new AuthResult(AuthOutcome.NOT_FOUND, null);
        }

        User user = maybeUser.get();

        if (!user.isActive()) {
            return new AuthResult(AuthOutcome.INACTIVE, user);
        }

        if (!BCrypt.checkpw(cleanPassword, user.getPasswordHash())) {
            return new AuthResult(AuthOutcome.WRONG_PASSWORD, user);
        }

        return new AuthResult(AuthOutcome.SUCCESS, user);
    }

    // =====================================================================
    // Navigation
    // =====================================================================

    /**
     * Swaps the current scene for the user dashboard that matches
     * the logged-in user's role.
     */
    private void navigateToDashboard(User user) {
        String fxmlPath;
        switch (user.getRole()) {
            case EXPLORER:
                fxmlPath = "/com/wildtrack/fxml/explorer-dashboard.fxml";
                break;
            case ADMIN:
                fxmlPath = "/com/wildtrack/fxml/admin-dashboard.fxml";
                break;
            case RESEARCHER:
                fxmlPath = "/com/wildtrack/fxml/researcher-dashboard.fxml";
                break;
            default:
                errorLabel.setText("Invalid role. Cannot continue");
                return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof ExplorerDashboardController c) {
                c.setUser(user);
            } else if (controller instanceof ResearcherDashboardController c) {
                c.setUser(user);
            } else if (controller instanceof AdminDashboardController c) {
                c.setUser(user);
            }

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - " + user.getRole().name());

        } catch (IOException e) {
            errorLabel.setText("Unable to load dashboard. Please try again later.");
        }
    }
}