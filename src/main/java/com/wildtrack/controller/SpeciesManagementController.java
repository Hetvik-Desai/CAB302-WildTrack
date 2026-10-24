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
 * Admin-only screen for managing species and migration records.
 * Every action checks isAdmin() first so only admins can make changes.
 */
public class SpeciesManagementController {
    // FXML fields for the species form and table.
    @FXML private Label statusLabel;    // shows messages to the admin.
    @FXML private TableView<Species> speciesTable;
    @FXML private TextField commonNameField;
    @FXML private TextField scientificNameField;
    @FXML private TextArea descriptionField;
    @FXML private TextArea funFactsField;
    @FXML private TextField conservationStatusField;
    @FXML private TextArea conservationNotesField;

    // FXML fields for the migration record form and table.
    @FXML private TableView<MigrationRecord> migrationTable;
    @FXML private ComboBox<MigrationRecordDAO.SpeciesOption> migrationSpeciesBox;
    @FXML private TextField regionField;
    @FXML private TextField latitudeField;
    @FXML private TextField longitudeField;
    @FXML private TextField dateField;
    @FXML private TextField sequenceField;
    @FXML private TextArea notesField;

    // services and DAO used to read and save data.
    // migrationDAO is also used directly to load the dropdown and table.
    private final SpeciesService speciesService = new SpeciesService(new SqliteSpeciesDAO(DatabaseConnection.getInstance()));
    private final MigrationRecordDAO migrationDAO = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());
    private final MigrationRecordService migrationService = new MigrationRecordService(migrationDAO);
    private User currentUser;

    // The row currently selected in each table (null means creating a new one).
    private Species selectedSpecies;
    private MigrationRecord selectedMigration;

    @FXML
    private void initialize() {
        //when the row is clicked, fill the form with that row's data.
        speciesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, value) -> showSpecies(value));
        migrationTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, value) -> showMigration(value));

        //setup the migration table columns.
        configureMigrationColumns();
    }

    // called by the dashboard. Throws an error if the user is not an admin.
    public void setCurrentUser(User user) {
        if (user == null || user.getRole() != User.Role.ADMIN) {
            throw new SecurityException("Only administrators can manage species and migration data.");
        }
        currentUser = user;
        refreshAll();
    }

    /** clears the form so the admin can enter a new species (nothing is saved yet). **/
    @FXML private void handleNewSpecies() {
        if (!isAdmin()) return;
        selectedSpecies = null;
        speciesTable.getSelectionModel().clearSelection();
        commonNameField.clear(); scientificNameField.clear(); descriptionField.clear(); funFactsField.clear();
        conservationStatusField.clear(); conservationNotesField.clear();
        statusLabel.setText("Enter the required common and scientific names, then save.");
    }

    /**
     * saves the form. creates a new species if none is selected. otherwise updates the selected one.
     */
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

    /** deactivates the species for confirmation.
     * The row is kept so the linked records are not lost.
     **/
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


    /** clears the migration form so the admin can add a new record. **/
    @FXML private void handleNewMigration() {
        if (!isAdmin()) return;
        selectedMigration = null;
        migrationTable.getSelectionModel().clearSelection();
        migrationSpeciesBox.getSelectionModel().clearSelection(); regionField.clear(); latitudeField.clear();
        longitudeField.clear(); dateField.clear(); sequenceField.clear(); notesField.clear();
        statusLabel.setText("Add or select a migration record. Date format: dd-MM-yyyy.");
    }

    /** saves the migration form. creates a new record or updates the selected one. **/
    @FXML private void handleSaveMigration() {
        if (!isAdmin()) return;
        MigrationRecordDAO.SpeciesOption species = migrationSpeciesBox.getValue();
        if (species == null) { statusLabel.setText("Choose the species for this migration record."); return; }
        try {
            // converts the text fields to numbers (sequence is optional).
            double latitude = Double.parseDouble(latitudeField.getText().trim());
            double longitude = Double.parseDouble(longitudeField.getText().trim());
            Integer sequence = sequenceField.getText() == null || sequenceField.getText().isBlank()
                    ? null : Integer.valueOf(sequenceField.getText().trim());

            // use a new record or the selected one, then copy the form values into it.
            MigrationRecord record = selectedMigration == null ? new MigrationRecord() : selectedMigration;
            record.setSpeciesId(species.getSpeciesId());
            record.setRegion(regionField.getText());
            record.setLatitude(latitude); record.setLongitude(longitude); record.setRecordDate(dateField.getText());
            record.setSequenceOrder(sequence); record.setNotes(notesField.getText());
            if (selectedMigration == null) migrationService.createRecord(record); else migrationService.updateRecord(record);
            refreshAll(); selectedMigration = null;
            statusLabel.setText("Migration record saved and available to the map and research views.");
        } catch (NumberFormatException e) {
            // The user typed something that is not a number.
            statusLabel.setText("Enter valid numbers for latitude, longitude and sequence order.");
        } catch (IllegalArgumentException e) {
            // The service rejected the data (e.g. bad coordinates or date).
            statusLabel.setText(e.getMessage());
        } catch (DataAccessException e) {
            // database problem.
            statusLabel.setText("Unable to save migration data. Please review the record and try again.");
        }
    }

    /** permanently deletes a migration record after confirmation. **/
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

    /** reloads the tables and dropdown from the database so the screen shows the latest data. **/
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

    /** creates the migration table columns and links each one to get a migration record property. **/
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

    // fills the species form with the selected row.
    private void showSpecies(Species value) {
        selectedSpecies = value;
        if (value == null) return;
        commonNameField.setText(value.getCommonName()); scientificNameField.setText(value.getScientificName());
        descriptionField.setText(value.getDescription()); funFactsField.setText(value.getFunFacts());
        conservationStatusField.setText(value.getConservationStatus()); conservationNotesField.setText(value.getConservationNotes());
    }

    // fills the migration form with the selected row, including the species dropdown.
    private void showMigration(MigrationRecord value) {
        selectedMigration = value;
        if (value == null) return;
        migrationSpeciesBox.getItems().stream().filter(s -> s.getSpeciesId() == value.getSpeciesId()).findFirst().ifPresent(migrationSpeciesBox::setValue);
        regionField.setText(value.getRegion()); latitudeField.setText(Double.toString(value.getLatitude()));
        longitudeField.setText(Double.toString(value.getLongitude())); dateField.setText(value.getRecordDate());
        sequenceField.setText(value.getSequenceOrder() == null ? "" : value.getSequenceOrder().toString()); notesField.setText(value.getNotes());
    }

    // returns true only if the current user is an admin.
    private boolean isAdmin() { return currentUser != null && currentUser.getRole() == User.Role.ADMIN; }
    private String blankToNull(String text) { return text == null || text.isBlank() ? null : text.trim(); }

    /** Returns to the admin dashboard. **/
    @FXML private void handleBack(ActionEvent event) {
        if (!isAdmin()) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/admin-dashboard.fxml"));
            Parent root = loader.load();
            loader.<AdminDashboardController>getController().setUser(currentUser);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack - Admin Dashboard");
        } catch (IOException e) {
            statusLabel.setText("Unable to return to the Admin dashboard.");
        }
    }
}
