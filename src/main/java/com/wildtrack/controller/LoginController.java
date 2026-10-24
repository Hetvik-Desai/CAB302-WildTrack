package com.wildtrack.controller;

import com.wildtrack.dao.DataAccessException;
import com.wildtrack.dao.SqliteUserDAO;
import com.wildtrack.dao.UserDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.User;
import com.wildtrack.service.DashboardRouter;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.util.Optional;

/**
 * Controller for the main login-screen.
 * Checks the user email, password, and then opens correct dashboard.
 */
public class LoginController {

// FXML fields related to login screen.
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;   //shows the password in plaintext.
    @FXML private Button passwordToggleButton;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private NavBarController navBarController;
    @FXML private ImageView passwordVisibilityIcon;

    // used to find users in database.
    private UserDAO userDAO = new SqliteUserDAO(DatabaseConnection.getInstance());

// lets tests replace the real database with a fake one.
    void setUserDAO(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @FXML
    private void initialize() {
        // shows the guest version of navigation bar.
        navBarController.showGuest();

        // Both fields always contain the same password.
        visiblePasswordField.textProperty()
                .bindBidirectional(passwordField.textProperty());

        // Starts with the password hidden.
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);
    }

    /**
     * switches between password hidden and visible
     */
    @FXML
    private void handlePasswordVisibilityToggle() {
        boolean revealPassword = !visiblePasswordField.isVisible();

        visiblePasswordField.setVisible(revealPassword);
        visiblePasswordField.setManaged(revealPassword);

        passwordField.setVisible(!revealPassword);
        passwordField.setManaged(!revealPassword);

        //choose the eye icon to match the current state
        String iconPath = revealPassword
                ? "/com/wildtrack/images/eye-open.png"
                : "/com/wildtrack/images/eye-closed.png";

        passwordVisibilityIcon.setImage(
                new Image(getClass().getResourceAsStream(iconPath))
        );
        passwordToggleButton.setAccessibleText(
                revealPassword ? "Hide password" : "Show password"
        );

        if (revealPassword) {
            visiblePasswordField.requestFocus();
            visiblePasswordField.positionCaret(visiblePasswordField.getLength());
        } else {
            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getLength());
        }
    }

// all possible results from login attempt
    enum AuthOutcome {
        SUCCESS,
        EMPTY_FIELDS,
        NOT_FOUND,
        INACTIVE,
        WRONG_PASSWORD,
        DB_ERROR
    }

// holds teh login result and user if found one.
    static class AuthResult {
        final AuthOutcome outcome;
        final User user;

        AuthResult(AuthOutcome outcome, User user) {
            this.outcome = outcome;
            this.user = user;
        }
    }

    /**
     * Function for user to login
     */
    @FXML
    private void handleLogin() {
        errorLabel.setText("");

        AuthResult result = authenticate(
                emailField.getText(),
                passwordField.getText()
        );

        switch (result.outcome) {
            case EMPTY_FIELDS ->
                    errorLabel.setText("Please enter a valid email and password");

            case DB_ERROR ->
                    errorLabel.setText("Unable to reach database. Please try again later.");

            case NOT_FOUND, WRONG_PASSWORD ->
                    errorLabel.setText("Incorrect email or password");

            case INACTIVE ->
                    errorLabel.setText("This account has been deactivated.");

            case SUCCESS -> navigateToDashboard(result.user);
        }
    }

    /**
     * checks the login details and returns the result (does not change the screen)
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

        //account has been deactivated
        if (!user.isActive()) {
            return new AuthResult(AuthOutcome.INACTIVE, user);
        }

        //compare the typed password with the hash password
        if (!BCrypt.checkpw(cleanPassword, user.getPasswordHash())) {
            return new AuthResult(AuthOutcome.WRONG_PASSWORD, user);
        }

        return new AuthResult(AuthOutcome.SUCCESS, user);
    }

    /**
     * opens a dashboard that matches the user role
     */
    private void navigateToDashboard(User user) {
        String fxmlPath;

        switch (user.getRole()) {
            case EXPLORER ->
                    fxmlPath = "/com/wildtrack/fxml/explorer-dashboard.fxml";
            case RESEARCHER ->
                    fxmlPath = "/com/wildtrack/fxml/researcher-dashboard.fxml";
            case ADMIN ->
                    fxmlPath = "/com/wildtrack/fxml/admin-dashboard.fxml";
            default -> {
                errorLabel.setText("Invalid role. Cannot continue.");
                return;
            }
        }

        try {
            //try to load a new screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            //passes the logged in user to dashboard controller
            Object controller = loader.getController();

            if (controller instanceof ExplorerDashboardController explorerController) {
                explorerController.setUser(user);
            } else if (controller instanceof ResearcherDashboardController researcherController) {
                researcherController.setUser(user);
            } else if (controller instanceof AdminDashboardController adminController) {
                adminController.setUser(user);
            }

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack - " + user.getRole().name());

        } catch (IOException e) {
            errorLabel.setText("Unable to load dashboard. Please try again later.");
        }
    }
}