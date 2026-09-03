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
import java.util.Objects;
import java.util.Optional;

/**
 * Handles US-S01 (login) and US-S02/S03 (routing by role after login).
 * Authenticates against user table and sends each role to its own dashboard screen. **/


public class LoginController {
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button loginButton;

    // used for now as login is a single operation; ******
    // a loginService will be introduced later; ******
    private final UserDAO userDAO = new SqliteUserDAO(DatabaseConnection.getInstance());

    @FXML
    private void handleLogin() {
        errorLabel.setText("");

        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter a valid email and password");
            return;
        }

        Optional<User> maybeUser;
        try {
            maybeUser = userDAO.findByEmail(email);
        } catch (DataAccessException e) {
            errorLabel.setText("Unable to reach database. Please try again later.");
            return;
        }
        if (maybeUser.isEmpty()) {
            errorLabel.setText("Incorrect email or password");
            return;
        }
        User user = maybeUser.get();

        if (!user.isActive()) {
            errorLabel.setText("This account has been deactived.");
            return;
        }

        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            errorLabel.setText("Incorrect email or password.");
            return;
        }

        navigateToDashboard(user);
    }

    /**
     * Loads the placeholder dashboard for the user's role and swaps the scene.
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

            // Placeholder dashboards will show who's logged in;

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
            stage.setTitle("wildtrack - " + user.getRole().name());
        } catch (IOException e) {
            errorLabel.setText("Unable to load dashboard. Please try again later.");
        }
    }
}


