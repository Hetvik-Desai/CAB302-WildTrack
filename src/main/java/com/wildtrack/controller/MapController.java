package com.wildtrack.controller;

import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.User;
import com.wildtrack.service.MapService;
import javafx.concurrent.Worker;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import com.wildtrack.dao.MigrationRecordDAO;
import javafx.scene.control.ComboBox;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MapController {

    @FXML
    private WebView webView;

    @FXML
    private ComboBox<MigrationRecordDAO.SpeciesOption> speciesSelector;

    @FXML
    private Label errorLabel;

    @FXML private TextField searchField;

    @FXML private ComboBox<String> regionSelector;

    @FXML private CheckBox hideFilterBox;
    @FXML private VBox filterPanel;

    private final List<MigrationRecordDAO.SpeciesOption> allSpecies = new ArrayList<>();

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
        //Listener for page state, if success load migration markers as
        //addMarker does not exist until leaflet has run
        engine.getLoadWorker().stateProperty().addListener((obs, old, state) -> {
            if (state == Worker.State.SUCCEEDED) {
                //Fill the dropdown
                allSpecies.addAll(mapService.getSpecies());
                speciesSelector.getItems().addAll(allSpecies);
                //Search bar for species listener
                searchField.textProperty().addListener((observed, oldV, text) -> {
                    String search = text.toLowerCase().trim();
                    speciesSelector.getItems().clear();
                    for (MigrationRecordDAO.SpeciesOption s : allSpecies) {
                        if (s.getCommonName().toLowerCase().contains(search)) {
                            speciesSelector.getItems().add(s);
                        }
                    }
                    speciesSelector.show();
                });
                //Listener
                speciesSelector.setOnAction(e -> {
                    MigrationRecordDAO.SpeciesOption selected = speciesSelector.getValue();
                    if (selected != null) {
                        List<MigrationRecord> route = mapService.getRouteForSpecies(selected.getSpeciesId());
                        String error = errorMessage(route);
                        if (error != null) {
                            errorLabel.setText(error);
                            engine.executeScript("clearRoute();");
                            engine.executeScript("clearMarkers();");
                        } else {
                            errorLabel.setText("");
                            engine.executeScript("clearMarkers();");
                            engine.executeScript("clearRoute();");
                            showRoute(selected.getSpeciesId());
                        }
                    }
                });

                //Region selector
                regionSelector.getItems().addAll(mapService.getRegions());
                regionSelector.setOnAction(e -> {
                    String region = regionSelector.getValue();
                    speciesSelector.getItems().clear();
                    if (region == null) {
                        speciesSelector.getItems().addAll(allSpecies);
                    } else {
                        speciesSelector.getItems().addAll(mapService.getSpeciesInRegion(region));
                    }
                });
            }});
        //HTML connector, triggers the above listener
        engine.load(getClass()
                .getResource("/com/wildtrack/html/map.html")
                .toExternalForm());
    }

    //Filter visibility toggle
    @FXML
    private void toggleFilterVis() {
        filterPanel.setVisible(!hideFilterBox.isSelected());
    }

    private void showRoute(int speciesId) {
        WebEngine engine = webView.getEngine();
        int currentYear = -1;

        //Loops through MigrationRecord, compile coords into an array
        for (MigrationRecord r : mapService.getRouteForSpecies(speciesId)) {
            java.time.LocalDate parsed = r.getParsedDate();
            if (parsed == null) {
                continue;   //skip records with an unreadable date
            }
            int year = r.getParsedDate().getYear();

            //A new year is a separate journey, so draw the previous one first
            if(currentYear != -1 && year != currentYear) {
                engine.executeScript("drawRoute();");
            }

            currentYear = year;

            //Adds routes and markers
            engine.executeScript(String.format("addRoutePoint(%f, %f);",
                    r.getLatitude(), r.getLongitude()));
            engine.executeScript(String.format("addMarker(%d, %f, %f, '%s');",
                    r.getSpeciesId(), r.getLatitude(), r.getLongitude(),
                    "Species " + r.getSpeciesId()));
        }

        //draw line
        engine.executeScript("drawRoute();");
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

    static String errorMessage(List<MigrationRecord> route) {
        if (route.isEmpty()) {
            return "No migration data available for this species.";
        }
        return null;
    }
}