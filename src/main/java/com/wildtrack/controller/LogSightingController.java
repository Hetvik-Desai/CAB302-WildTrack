package com.wildtrack.controller;

import com.wildtrack.model.Sighting;
import com.wildtrack.model.Species;
import com.wildtrack.service.SightingService;
import com.wildtrack.service.SpeciesService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.time.format.DateTimeFormatter;

public class LogSightingController {

    @FXML private ComboBox<Species> speciesComboBox;
    @FXML private TextField latitudeField;
    @FXML private TextField longitudeField;
    @FXML private DatePicker sightedDatePicker;
    @FXML private TextArea descriptionArea;
    @FXML private Label errorLabel;

    private SightingService sightingService;
    private int currentUserId;
    private Runnable onDone; // called when form should close (submitted or cancelled)
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public void init(SpeciesService speciesService, SightingService sightingService,
                     int currentUserId, Runnable onDone) {
        this.sightingService = sightingService;
        this.currentUserId = currentUserId;
        this.onDone = onDone;

        List<Species> allSpecies = speciesService.getAllSpecies();
        speciesComboBox.getItems().setAll(allSpecies);
        speciesComboBox.setConverter(new StringConverter<Species>() {
            @Override
            public String toString(Species species) {
                return species == null ? "" : species.getCommonName();
            }
            @Override
            public Species fromString(String string) {
                return null;
            }
        });
    }

    @FXML
    private void onSubmit() {
        errorLabel.setVisible(false);
        try {
            double lat = Double.parseDouble(latitudeField.getText().trim());
            double lon = Double.parseDouble(longitudeField.getText().trim());

            Species selected = speciesComboBox.getValue();
            LocalDate date = sightedDatePicker.getValue();

            Sighting sighting = new Sighting();
            sighting.setUserId(currentUserId);
            sighting.setSpeciesId(selected != null ? selected.getSpeciesId() : 0);
            sighting.setLatitude(lat);
            sighting.setLongitude(lon);
            sighting.setSightedAt(date != null ? date.format(DATE_FORMAT) : null);
            sighting.setDescription(descriptionArea.getText());

            sightingService.logSighting(sighting);

            Alert confirm = new Alert(Alert.AlertType.INFORMATION, "Your sighting has been recorded and is pending review.");
            confirm.setHeaderText("Sighting logged");
            confirm.showAndWait();

            if (onDone != null) {
                onDone.run(); // go back to the list
            }

        } catch (NumberFormatException e) {
            errorLabel.setStyle("-fx-text-fill: #cc0000;");
            errorLabel.setText("Latitude and longitude must be numbers.");
            errorLabel.setVisible(true);
        } catch (IllegalArgumentException e) {
            errorLabel.setStyle("-fx-text-fill: #cc0000;");
            errorLabel.setText(e.getMessage());
            errorLabel.setVisible(true);
        }
    }

    @FXML
    private void onCancel() {
        if (onDone != null) {
            onDone.run(); // just go back, nothing saved
        }
    }
}