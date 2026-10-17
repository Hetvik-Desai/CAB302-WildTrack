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
 * Controls login authentication, password visibility, and dashboard routing.
 */
public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField visiblePasswordField;
    @FXML private Button passwordToggleButton;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private NavBarController navBarController;
    @FXML private ImageView passwordVisibilityIcon;

    private UserDAO userDAO = new SqliteUserDAO(DatabaseConnection.getInstance());

    void setUserDAO(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @FXML
    private void initialize() {
        navBarController.showGuest();

        // Both fields always contain the same password.
        visiblePasswordField.textProperty()
                .bindBidirectional(passwordField.textProperty());

        // Start with the password hidden.
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);
    }

    @FXML
    private void handlePasswordVisibilityToggle() {
        boolean revealPassword = !visiblePasswordField.isVisible();

        visiblePasswordField.setVisible(revealPassword);
        visiblePasswordField.setManaged(revealPassword);

        passwordField.setVisible(!revealPassword);
        passwordField.setManaged(!revealPassword);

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

    enum AuthOutcome {
        SUCCESS,
        EMPTY_FIELDS,
        NOT_FOUND,
        INACTIVE,
        WRONG_PASSWORD,
        DB_ERROR
    }

    static class AuthResult {
        final AuthOutcome outcome;
        final User user;

        AuthResult(AuthOutcome outcome, User user) {
            this.outcome = outcome;
            this.user = user;
        }
    }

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
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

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