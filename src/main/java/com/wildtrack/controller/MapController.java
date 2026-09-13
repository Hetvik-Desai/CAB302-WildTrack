package com.wildtrack.controller;

import com.wildtrack.model.Sighting;
import com.wildtrack.model.User;
import com.wildtrack.service.MapService;
import javafx.concurrent.Worker;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class MapController {

    @FXML private WebView webView;

    private final MapService mapService = new MapService();

    // Carried over from the dashboard so the Back button can return to it
    // with the user still "logged in" (no re-fetching from the DB).
    private User currentUser;

    /** Called by whoever navigates here, so the Back button knows who to return to. */
    public void setUser(User user) {
        this.currentUser = user;
    }

    @FXML
    public void initialize() {
        //WebEngine, used to load pages and run javascript against
        WebEngine engine = webView.getEngine();
        //Listener for page state, if success load sighting markers as
        //addMarker does not exist until leaflet has run
        engine.getLoadWorker().stateProperty().addListener((obs, old, state) -> {
            if (state == Worker.State.SUCCEEDED) {
                for (Sighting s : mapService.getAllSightings()) {
                    engine.executeScript(String.format(Locale.US,
                            "addMarker(%d, %f, %f, '%s');",
                            s.getId(), s.getLatitude(), s.getLongitude(),
                            "Sighting " + s.getId()));
                }
            }
        });
        //HTML connector, triggers the above listener
        engine.load(getClass()
                .getResource("/com/wildtrack/html/map.html")
                .toExternalForm());
    }

    /** Routes back to whichever dashboard the user came from - both Explorer and Researcher can reach the map now. */
    @FXML
    private void handleBack(ActionEvent event) {
        if (currentUser == null) {
            return;
        }

        String fxmlPath;
        switch (currentUser.getRole()) {
            case EXPLORER:
                fxmlPath = "/com/wildtrack/fxml/explorer-dashboard.fxml";
                break;
            case RESEARCHER:
                fxmlPath = "/com/wildtrack/fxml/researcher-dashboard.fxml";
                break;
            default:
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
            // No error label available on this screen to show a message in -
            // safest fallback is to just not navigate, rather than crash.
        }
    }
}