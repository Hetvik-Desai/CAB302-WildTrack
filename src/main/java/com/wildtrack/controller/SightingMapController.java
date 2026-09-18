    package com.wildtrack.controller;

    import com.wildtrack.globe.GlobeView;
    import javafx.fxml.FXML;
    import javafx.scene.layout.StackPane;

    public class SightingMapController {

        @FXML private StackPane globeContainer;

        private final GlobeView globe = new GlobeView();

        //Adds the globe to the container
        @FXML public void initialize() {
            globeContainer.getChildren().add(globe.getView());
        }

        // Places a marker on the globe at the given coordinates
        public void showSighting(double lat, double lon) {
            globe.showSighting(lat, lon);
        }

        //Clears all markers
        public void clearMarkers() {
            globe.clearMarkers();
        }
    }