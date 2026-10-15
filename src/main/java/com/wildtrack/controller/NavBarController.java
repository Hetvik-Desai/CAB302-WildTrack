package com.wildtrack.controller;

import com.wildtrack.model.User;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import com.wildtrack.dao.SqliteSightingDAO;
import com.wildtrack.dao.SqliteSpeciesDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.service.DashboardRouter;
import com.wildtrack.service.SightingService;
import com.wildtrack.service.SpeciesService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.Node;
import javafx.scene.image.ImageView;

/**
 * Controller for the shared top navigation bar (nav-bar.fxml).
 * Shows the menu items that match the logged-in user's role and highlights
 * the page the user is currently on.
 */
public class NavBarController {

    @FXML private HBox navBox;
    @FXML private Label roleLabel;
    @FXML private ImageView avatarView;
    @FXML private HBox guestBox;
    @FXML private Hyperlink homeLink;

    private User currentUser;

    /**
     * Runs once after nav-bar.fxml loads. Stops the WILDTRACK link from showing a
     * focus ring every time a new screen opens (it still gets focus when Tab is pressed).
     */
    @FXML
    private void initialize() {
        homeLink.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> newScene.getRoot().requestFocus());
            }
        });
        // Hyperlink already opens with Space; this makes Enter work as well.
        homeLink.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                goHome();
                event.consume();
            }
        });
    }

    /**
     * Fills in the role name and the role's menu, highlighting activePage.
     */
    public void setUser(User user, String activePage) {
        this.currentUser = user;
        show(avatarView, true);
        show(roleLabel, true);
        show(guestBox, false);
        String role = user.getRole().name();
        roleLabel.setText(role.charAt(0) + role.substring(1).toLowerCase());
        roleLabel.setOnMouseClicked(event -> open("Profile"));
        // Keyboard users can reach the role label with Tab and open the profile with Enter or Space.
        roleLabel.setFocusTraversable(true);
        roleLabel.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                open("Profile");
            }
        });

        navBox.getChildren().clear();
        switch (user.getRole()) {
            case EXPLORER -> addLinks(activePage, "Map", "Species", "Sightings");
            case RESEARCHER -> addLinks(activePage, "Map", "Migration History", "Tools", "Sightings", "Species");
            default -> addLinks(activePage, "Home");
        }
    }

    private void addLinks(String activePage, String... names) {
        for (String name : names) {
            Label link = new Label(name);
            link.getStyleClass().add("app-nav-link");
            if (name.equals(activePage)) {
                link.getStyleClass().add("app-nav-link-active");
            } else {
                link.setOnMouseClicked(event -> open(name));
                // Keyboard users can Tab to a menu link and open it with Enter or Space.
                link.setFocusTraversable(true);
                link.setOnKeyPressed(event -> {
                    if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                        open(name);
                    }
                });
            }
            navBox.getChildren().add(link);
        }
    }

    /**
     * Takes the logged-in user to the dashboard that belongs to their role.
     * Does nothing when nobody is logged in (for example on the login screen).
     */
    @FXML
    private void goHome() {
        if (currentUser == null) {
            return;
        }

        try {
            String fxml = DashboardRouter.dashboardFxmlFor(currentUser.getRole());
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/" + fxml));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof ExplorerDashboardController c) {
                c.setUser(currentUser);
            } else if (controller instanceof ResearcherDashboardController c) {
                c.setUser(currentUser);
            } else if (controller instanceof AdminDashboardController c) {
                c.setUser(currentUser);
            }

            Stage stage = (Stage) navBox.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack - " + currentUser.getRole().name());
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }
    }

    /**
     * Opens the screen that matches a nav link.
     */
    private void open(String page) {
        String fxml = switch (page) {
            case "Map" -> "map.fxml";
            case "Migration History" -> "Timeline.fxml";
            case "Tools" -> "researcher-tools.fxml";
            case "Sightings" -> "Sightings.fxml";
            case "Species" -> "species-list-view.fxml";
            case "Profile" -> "user-profile.fxml";
            default -> null;
        };
        if (fxml == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/" + fxml));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof MapController c) {
                c.setUser(currentUser);
            } else if (controller instanceof TimelineController c) {
                c.setUser(currentUser);
            } else if (controller instanceof ResearcherToolsController c) {
                c.setCurrentUser(currentUser);
            } else if (controller instanceof SightingsController c) {
                c.init(new SightingService(new SqliteSightingDAO(DatabaseConnection.getInstance())), currentUser);
            } else if (controller instanceof SpeciesListController c) {
                c.init(new SpeciesService(new SqliteSpeciesDAO(DatabaseConnection.getInstance())), currentUser);
            } else if (controller instanceof UserProfileController c) {
                c.setUser(currentUser);
            }

            Stage stage = (Stage) navBox.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack - " + page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showGuest() {
        navBox.getChildren().clear();
        show(avatarView, false);
        show(roleLabel, false);
        show(guestBox, true);
    }

    private void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }
}