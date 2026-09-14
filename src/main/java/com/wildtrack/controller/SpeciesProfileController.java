package com.wildtrack.controller;

import com.wildtrack.model.Species;
import com.wildtrack.service.SpeciesService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.Optional;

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
    private Label conservationNotesLabel;

    @FXML
    private Label noDataLabel;

    private SpeciesService speciesService;

    public void init(SpeciesService speciesService, int speciesId) {
        this.speciesService = speciesService;
        loadSpecies(speciesId);
    }

    private void loadSpecies(int speciesId) {
        Optional<Species> speciesOpt = speciesService.getSpeciesProfile(speciesId);

        if (speciesOpt.isEmpty()) {
            showNoDataMessage();
            return;
        }

        Species species = speciesOpt.get();
        commonNameLabel.setText(species.getCommonName());
        scientificNameLabel.setText(species.getScientificName());

        descriptionLabel.setText(
                species.getDescription() != null ? species.getDescription() : "No description available.");
        funFactsLabel.setText(
                species.getFunFacts() != null ? species.getFunFacts() : "No fun facts available.");

        if (species.getConservationStatus() != null) {
            conservationStatusLabel.setText("Conservation status: " + species.getConservationStatus());
        } else {
            conservationStatusLabel.setText("Conservation status: not available");
        }

        conservationNotesLabel.setText(
                species.getConservationNotes() != null
                        ? species.getConservationNotes()
                        : "No conservation notes available.");

        noDataLabel.setVisible(false);
    }

    private void showNoDataMessage() {
        noDataLabel.setText("No data available for this species.");
        noDataLabel.setVisible(true);
        commonNameLabel.setText("");
        scientificNameLabel.setText("");
        descriptionLabel.setText("");
        funFactsLabel.setText("");
        conservationStatusLabel.setText("");
        conservationNotesLabel.setText("");
    }
}