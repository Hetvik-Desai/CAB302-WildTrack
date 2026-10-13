    package com.wildtrack.controller;

    import com.wildtrack.globe.GlobeView;
    import javafx.fxml.FXML;
    import javafx.scene.layout.StackPane;

    /**
     * Wraps the 3D globe in a StackPane so it can be embedded in an FXML screen.
     * The sightings list calls showSighting(double, double) when its
     * selection changes
     */
    public class SightingMapController {

        @FXML private StackPane globeContainer;

        private final GlobeView globe = new GlobeView();

        /**
         * Adds the globe to the container once FXML injection has finished.
         */
        @FXML public void initialize() {
            globeContainer.getChildren().add(0, globe.getView());
        }

        /**
         * Places a marker on the globe at the given coordinates.
         *
         * @param lat latitude in degrees
         * @param lon longitude in degrees
         */
        public void showSighting(double lat, double lon) {
            globe.showSighting(lat, lon);
        }

        /**
         * Clears all markers from the globe.
         */
        public void clearMarkers() {
            globe.clearMarkers();
        }
    }