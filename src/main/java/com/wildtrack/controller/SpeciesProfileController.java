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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.net.URL;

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
            stage.getScene().setRoot(root);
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

        loadPhotos(species);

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
        clearPhotos();

    }

    @FXML private ImageView speciesImageView;
    @FXML private ImageView galleryPhoto1;
    @FXML private ImageView galleryPhoto2;
    @FXML private ImageView galleryPhoto3;

    private void loadPhotos(Species species) {
        setPhoto(speciesImageView, speciesService.getMainPhotoPath(species));
        setPhoto(galleryPhoto1, speciesService.getGalleryPhotoPath(species, 1));
        setPhoto(galleryPhoto2, speciesService.getGalleryPhotoPath(species, 2));
        setPhoto(galleryPhoto3, speciesService.getGalleryPhotoPath(species, 3));
    }

    private void setPhoto(ImageView view, String path) {
        if (speciesService.photoExists(path)) {
            URL url = getClass().getResource(path);
            Image image = new Image(url.toExternalForm());
            view.setImage(image);

            double w = view.getFitWidth();
            double h = view.getFitHeight();
            double ratio = Math.max(w / image.getWidth(), h / image.getHeight());
            double cropW = w / ratio;
            double cropH = h / ratio;
            view.setViewport(new javafx.geometry.Rectangle2D(
                    (image.getWidth() - cropW) / 2,
                    (image.getHeight() - cropH) / 2,
                    cropW, cropH));
        } else {
            view.setImage(null);
        }
    }

    private void clearPhotos() {
        speciesImageView.setImage(null);
        galleryPhoto1.setImage(null);
        galleryPhoto2.setImage(null);
        galleryPhoto3.setImage(null);
    }
}
