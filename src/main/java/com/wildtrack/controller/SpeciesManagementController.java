package com.wildtrack.controller;

import com.wildtrack.dao.DataAccessException;
import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SpeciesDAO;
import com.wildtrack.dao.SqliteMigrationRecordDAO;
import com.wildtrack.dao.SqliteSpeciesDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.Species;
import com.wildtrack.model.User;
import com.wildtrack.service.SpeciesService;
import com.wildtrack.service.MigrationRecordService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

import java.util.List;

/**
 * Admin-only editing for species and the migration records shown by the map and research tools.
 * Every handler calls isAdmin() first as a defence-in-depth check, on top of the
 * role check already done in setCurrentUser().
 */
public class SpeciesManagementController {
    @FXML private Label statusLabel;
    @FXML private TableView<Species> speciesTable;
    @FXML private TextField commonNameField;
    @FXML private TextField scientificNameField;
    @FXML private TextArea descriptionField;
    @FXML private TextArea funFactsField;
    @FXML private TextField conservationStatusField;
    @FXML private TextArea conservationNotesField;
    @FXML private TableView<MigrationRecord> migrationTable;
    @FXML private ComboBox<MigrationRecordDAO.SpeciesOption> migrationSpeciesBox;
    @FXML private TextField regionField;
    @FXML private TextField latitudeField;
    @FXML private TextField longitudeField;
    @FXML private TextField dateField;
    @FXML private TextField sequenceField;
    @FXML private TextArea notesField;

    // migrationDAO is kept directly (not just wrapped in migrationService)
    private final SpeciesService speciesService = new SpeciesService(new SqliteSpeciesDAO(DatabaseConnection.getInstance()));
    private final MigrationRecordDAO migrationDAO = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());
    private final MigrationRecordService migrationService = new MigrationRecordService(migrationDAO);
    private User currentUser;
    private Species selectedSpecies;
    private MigrationRecord selectedMigration;

    @FXML
    private void initialize() {
        speciesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, value) -> showSpecies(value));
        migrationTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, value) -> showMigration(value));
        configureMigrationColumns();
    }

    // Entry point called by the dashboard when navigating here. Throws rather than silently failing if a non-admin somehow reaches this screen
    public void setCurrentUser(User user) {
        if (user == null || user.getRole() != User.Role.ADMIN) {
            throw new SecurityException("Only administrators can manage species and migration data.");
        }
        currentUser = user;
        refreshAll();
    }

    // Clears the form and selection so the admin can enter a brand new species.
    // Nothing is saved until handleSaveSpecies() runs.
    @FXML private void handleNewSpecies() {
        if (!isAdmin()) return;
        selectedSpecies = null;
        speciesTable.getSelectionModel().clearSelection();
        commonNameField.clear(); scientificNameField.clear(); descriptionField.clear(); funFactsField.clear();
        conservationStatusField.clear(); conservationNotesField.clear();
        statusLabel.setText("Enter the required common and scientific names, then save.");
    }

    // Reuses one form for both create and edit: if selectedSpecies is null we are creating a new record,
    // otherwise we are updating the one that was loaded into the form by showSpecies().
    @FXML private void handleSaveSpecies() {
        if (!isAdmin()) return;
        Species species = selectedSpecies == null ? new Species() : selectedSpecies;
        species.setCommonName(commonNameField.getText());
        species.setScientificName(scientificNameField.getText());
        species.setDescription(descriptionField.getText());
        species.setFunFacts(funFactsField.getText());
        species.setConservationStatus(conservationStatusField.getText());
        species.setConservationNotes(conservationNotesField.getText());
        boolean creating = selectedSpecies == null;
        try {
            if (creating) speciesService.createSpecies(species);
            else speciesService.updateSpecies(species);
            refreshAll();
            statusLabel.setText(creating ? "Species created." : "Species changes saved.");
            selectedSpecies = null;
        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        } catch (DataAccessException e) {
            statusLabel.setText("Unable to save species. Check for duplicate names and try again.");
        }
    }

    // delete only (US-A04): confirms with the admin, then deactivates
    // rather than removing the row, so linked migration/sighting records stay intact.
    @FXML private void handleDeactivateSpecies() {
        if (!isAdmin()) return;
        if (selectedSpecies == null) {
            statusLabel.setText("Select a species record to deactivate.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Deactivate species");
        confirmation.setHeaderText("Deactivate " + selectedSpecies.getCommonName() + "?");
        confirmation.setContentText("The species will no longer appear in active lists. Its migration and sighting records will be kept.");
        if (confirmation.showAndWait().filter(ButtonType.OK::equals).isEmpty()) return;
        try {
            speciesService.deactivateSpecies(currentUser, selectedSpecies.getSpeciesId());   // changed: passes currentUser
            handleNewSpecies();
            refreshAll();
            statusLabel.setText("Species deactivated. Related data has been retained.");
        } catch (SecurityException e) {                                                      // new catch
            statusLabel.setText("You are not authorised to deactivate species.");
        } catch (DataAccessException | IllegalArgumentException e) {
            statusLabel.setText("Unable to deactivate this species. Please refresh and try again.");
        }
    }

    @FXML private void handleNewMigration() {
        if (!isAdmin()) return;
        selectedMigration = null;
        migrationTable.getSelectionModel().clearSelection();
        migrationSpeciesBox.getSelectionModel().clearSelection(); regionField.clear(); latitudeField.clear();
        longitudeField.clear(); dateField.clear(); sequenceField.clear(); notesField.clear();
        statusLabel.setText("Add or select a migration record. Date format: dd-MM-yyyy.");
    }

    // Parses and validates raw text field input (numbers, optional sequence)
    // before building the record - NumberFormatException here means bad user input,
    // separate from IllegalArgumentException thrown by the service for business-rule violations (e.g. invalid coordinates/date).
    @FXML private void handleSaveMigration() {
        if (!isAdmin()) return;
        MigrationRecordDAO.SpeciesOption species = migrationSpeciesBox.getValue();
        if (species == null) { statusLabel.setText("Choose the species for this migration record."); return; }
        try {
            double latitude = Double.parseDouble(latitudeField.getText().trim());
            double longitude = Double.parseDouble(longitudeField.getText().trim());
            Integer sequence = sequenceField.getText() == null || sequenceField.getText().isBlank()
                    ? null : Integer.valueOf(sequenceField.getText().trim());
            MigrationRecord record = selectedMigration == null ? new MigrationRecord() : selectedMigration;
            record.setSpeciesId(species.getSpeciesId());
            record.setRegion(regionField.getText());
            record.setLatitude(latitude); record.setLongitude(longitude); record.setRecordDate(dateField.getText());
            record.setSequenceOrder(sequence); record.setNotes(notesField.getText());
            if (selectedMigration == null) migrationService.createRecord(record); else migrationService.updateRecord(record);
            refreshAll(); selectedMigration = null;
            statusLabel.setText("Migration record saved and available to the map and research views.");
        } catch (NumberFormatException e) {
            statusLabel.setText("Enter valid numbers for latitude, longitude and sequence order.");
        } catch (IllegalArgumentException e) {
            statusLabel.setText(e.getMessage());
        } catch (DataAccessException e) {
            statusLabel.setText("Unable to save migration data. Please review the record and try again.");
        }
    }

    // Unlike species, migration records are hard-deleted after confirmation - there's no "deactivate"
    // concept for individual migration points.
    @FXML private void handleDeleteMigration() {
        if (!isAdmin()) return;
        if (selectedMigration == null) {
            statusLabel.setText("Select a migration record to delete.");
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Delete migration record");
        confirmation.setHeaderText("Delete migration record " + selectedMigration.getMigrationId() + "?");
        confirmation.setContentText("This action permanently removes the selected migration record from the map and research views.");
        if (confirmation.showAndWait().filter(ButtonType.OK::equals).isEmpty()) return;
        try {
            migrationService.deleteRecord(selectedMigration.getMigrationId());
            handleNewMigration();
            refreshAll();
            statusLabel.setText("Migration record deleted.");
        } catch (DataAccessException e) {
            statusLabel.setText("Unable to delete this migration record. Please refresh and try again.");
        }
    }

    // Reloads all three data sources (species table, migration species dropdown, migration table) from the DB.
    // Called after every create/update/delete so the UI reflects the latest saved state.
    private void refreshAll() {
        try {
            List<Species> species = speciesService.getAllSpecies();
            speciesTable.setItems(FXCollections.observableArrayList(species));
            migrationSpeciesBox.setItems(FXCollections.observableArrayList(migrationDAO.findActiveSpeciesOptions()));
            migrationTable.setItems(FXCollections.observableArrayList(migrationDAO.findAll()));
        } catch (DataAccessException e) {
            statusLabel.setText("Unable to load management data. Please try again later.");
        }
    }

    // One-time setup of the migration table's columns, binding each column to a MigrationRecord property
    private void configureMigrationColumns() {
        TableColumn<MigrationRecord, Integer> id = new TableColumn<>("ID");
        id.setCellValueFactory(new PropertyValueFactory<>("migrationId"));
        TableColumn<MigrationRecord, Integer> species = new TableColumn<>("Species ID");
        species.setCellValueFactory(new PropertyValueFactory<>("speciesId"));
        TableColumn<MigrationRecord, String> region = new TableColumn<>("Region");
        region.setCellValueFactory(new PropertyValueFactory<>("region"));
        TableColumn<MigrationRecord, Double> latitude = new TableColumn<>("Latitude");
        latitude.setCellValueFactory(new PropertyValueFactory<>("latitude"));
        TableColumn<MigrationRecord, Double> longitude = new TableColumn<>("Longitude");
        longitude.setCellValueFactory(new PropertyValueFactory<>("longitude"));
        TableColumn<MigrationRecord, String> date = new TableColumn<>("Date");
        date.setCellValueFactory(new PropertyValueFactory<>("recordDate"));
        migrationTable.getColumns().setAll(List.of(id, species, region, latitude, longitude, date));
    }

    // Populates the form fields when a row is selected in speciesTable.
    // Triggered by the listener registered in initialize().
    private void showSpecies(Species value) {
        selectedSpecies = value;
        if (value == null) return;
        commonNameField.setText(value.getCommonName()); scientificNameField.setText(value.getScientificName());
        descriptionField.setText(value.getDescription()); funFactsField.setText(value.getFunFacts());
        conservationStatusField.setText(value.getConservationStatus()); conservationNotesField.setText(value.getConservationNotes());
    }

    // Populates the form fields when a row is selected in migrationTable,
    // including re-selecting the matching species in the dropdown.
    private void showMigration(MigrationRecord value) {
        selectedMigration = value;
        if (value == null) return;
        migrationSpeciesBox.getItems().stream().filter(s -> s.getSpeciesId() == value.getSpeciesId()).findFirst().ifPresent(migrationSpeciesBox::setValue);
        regionField.setText(value.getRegion()); latitudeField.setText(Double.toString(value.getLatitude()));
        longitudeField.setText(Double.toString(value.getLongitude())); dateField.setText(value.getRecordDate());
        sequenceField.setText(value.getSequenceOrder() == null ? "" : value.getSequenceOrder().toString()); notesField.setText(value.getNotes());
    }

    private boolean isAdmin() { return currentUser != null && currentUser.getRole() == User.Role.ADMIN; }
    private String blankToNull(String text) { return text == null || text.isBlank() ? null : text.trim(); }

    @FXML private void handleBack(ActionEvent event) {
        if (!isAdmin()) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/admin-dashboard.fxml"));
            Parent root = loader.load();
            loader.<AdminDashboardController>getController().setUser(currentUser);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - Admin Dashboard");
        } catch (IOException e) {
            statusLabel.setText("Unable to return to the Admin dashboard.");
        }
    }
}
