package com.wildtrack.controller;

import com.wildtrack.model.Sighting;
import com.wildtrack.service.MapService;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.util.Locale;

public class MapController {

    @FXML private WebView webView;

    private final MapService mapService = new MapService();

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
}