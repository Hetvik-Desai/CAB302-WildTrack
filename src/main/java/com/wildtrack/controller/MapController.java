package com.wildtrack.controller;

import com.wildtrack.model.MigrationRecord;
import com.wildtrack.service.MapService;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class MapController {

    @FXML private WebView webView;

    private final MapService mapService = new MapService();

    @FXML
    public void initialize() {
        //WebEngine, used to load pages and run javascript against
        WebEngine engine = webView.getEngine();
        //Listener for page state, if success load migration markers as
        //addMarker does not exist until leaflet has run
        engine.getLoadWorker().stateProperty().addListener((obs, old, state) -> {
            if (state == Worker.State.SUCCEEDED) {
                for (MigrationRecord r : mapService.getAllRecords()) {
                    engine.executeScript(String.format(
                        "addMarker(%d, %f, %f, '%s');",
                        r.getSpeciesId(), r.getLatitude(), r.getLongitude(),
                        "Species " + r.getSpeciesId()));
                }
            }
        });
        //HTML connector, triggers the above listener
        engine.load(getClass()
                .getResource("/com/wildtrack/html/map.html")
                .toExternalForm());
    }
}