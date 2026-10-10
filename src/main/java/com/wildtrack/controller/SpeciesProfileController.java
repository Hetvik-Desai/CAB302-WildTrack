package com.wildtrack.controller;

import com.wildtrack.model.Species;
import com.wildtrack.model.User;
import com.wildtrack.service.SpeciesService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class SpeciesProfileController {

    @FXML
    private NavBarController navBarController;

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

    @FXML
    private Button backToSpeciesButton;

    private SpeciesService speciesService;
    private User currentUser;

    public void init(SpeciesService speciesService, User currentUser, int speciesId) {
        this.speciesService = speciesService;
        this.currentUser = currentUser;
        navBarController.setUser(currentUser, "Species");
        loadSpecies(speciesId);
    }

    @FXML
    private void handleBackToSpecies(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/species-list-view.fxml"));
            Parent root = loader.load();

            SpeciesListController controller = loader.getController();
            controller.init(speciesService, currentUser);

            Stage stage = (Stage) backToSpeciesButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - Species Selection");
        } catch (IOException e) {
            e.printStackTrace();
        }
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
