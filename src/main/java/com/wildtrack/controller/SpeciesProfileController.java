package com.wildtrack.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Controller for the Species Profile screen (species-profile.fxml).
 *
 * Sprint 1 version: shows hardcoded Humpback Whale data so we can
 * confirm the screen and layout work. Sprint 2 will replace the
 * hardcoded values in initialize() with a real call to
 * SpeciesService.getSpeciesProfile(speciesId) and handle the
 * "species not found" case using noDataLabel (US-S04).
 */
public class SpeciesProfileController {

    @FXML
    private Label commonNameLabel;

    @FXML
    private Label scientificNameLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label funFactsLabel;

    @FXML
    private Label conservationStatusLabel;

    @FXML
    private Label noDataLabel;

    // not used for images yet -- reserved for when real photos are added
    // (see speciesImageView in the FXML)

    @FXML
    private Button viewMigrationRouteButton;

    /**
     * FXMLLoader calls this automatically once the FXML is loaded.
     * For now it just fills in placeholder data so the screen has
     * something to show.
     */
    @FXML
    public void initialize() {
        commonNameLabel.setText("Humpback Whale");
        scientificNameLabel.setText("Megaptera novaeangliae");
        descriptionLabel.setText("A large baleen whale known for long migrations.");
        funFactsLabel.setText("Fun fact: they can travel over 8,000 km a year.");
        conservationStatusLabel.setText("Conservation status: Least Concern");
        noDataLabel.setVisible(false);

        // TODO: once the Map screen (US-E01) exists, make this button
        // navigate there filtered to the current species instead of
        // doing nothing.
        viewMigrationRouteButton.setOnAction(event ->
                System.out.println("View migration route clicked -- navigation not built yet"));
    }
}