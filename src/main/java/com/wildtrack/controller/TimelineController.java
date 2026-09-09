package com.wildtrack.controller;

import com.wildtrack.dao.DataAccessException;
import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.MigrationRecordDAO.SpeciesOption;
import com.wildtrack.dao.SqliteMigrationRecordDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.User;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

/**
 * Controller for the migration timeline screen (timeline.fxml).
 * Sprint 2 (US-R09, basic version): lets a Researcher pick a species and
 * see its migration history in date order. Pattern-change alerts
 * (US-R10/US-R11) and period navigation are added in Sprint 3.
 */
public class TimelineController {

    // =====================================================================
    // FXML-injected fields
    // =====================================================================

    @FXML private ComboBox<SpeciesOption> speciesComboBox;
    @FXML private TableView<MigrationRecord> timelineTable;
    @FXML private TableColumn<MigrationRecord, String> dateColumn;
    @FXML private TableColumn<MigrationRecord, String> regionColumn;
    @FXML private TableColumn<MigrationRecord, String> notesColumn;
    @FXML private Label noDataLabel;
    @FXML private Label errorLabel;
    @FXML private Button backButton;

    // Not final - tests can swap this out for a fake, same seam as LoginController.
    private MigrationRecordDAO migrationRecordDAO = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());

    private User currentUser;

    /** Package-private on purpose - only a future TimelineControllerTest needs this. */
    void setMigrationRecordDAO(MigrationRecordDAO migrationRecordDAO) {
        this.migrationRecordDAO = migrationRecordDAO;
    }

    /** Lets the caller pass the logged-in user through for the Back button. */
    public void setUser(User user) {
        this.currentUser = user;
    }

    // =====================================================================
    // Setup
    // =====================================================================

    @FXML
    public void initialize() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("displayDate"));
        regionColumn.setCellValueFactory(new PropertyValueFactory<>("region"));
        notesColumn.setCellValueFactory(new PropertyValueFactory<>("notes"));

        loadSpeciesOptions();

        speciesComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadTimelineFor(newVal);
            }
        });
    }

    // =====================================================================
    // Data loading
    // =====================================================================

    private void loadSpeciesOptions() {
        try {
            List<SpeciesOption> options = migrationRecordDAO.findActiveSpeciesOptions();
            speciesComboBox.setItems(FXCollections.observableArrayList(options));

            if (options.isEmpty()) {
                showError("No species are available yet.");
            } else {
                speciesComboBox.getSelectionModel().selectFirst();
            }
        } catch (DataAccessException e) {
            showError("Unable to load the species list. Please try again later.");
        }
    }

    private void loadTimelineFor(SpeciesOption species) {
        errorLabel.setText("");
        try {
            List<MigrationRecord> records = migrationRecordDAO.findBySpeciesId(species.getSpeciesId());

            if (records.isEmpty()) {
                // US-S04: missing data is shown as an explicit message, never as an empty/blank table.
                timelineTable.setItems(FXCollections.observableArrayList());
                noDataLabel.setText("No migration data available for " + species.getCommonName() + ".");
                noDataLabel.setVisible(true);
            } else {
                noDataLabel.setVisible(false);
                timelineTable.setItems(FXCollections.observableArrayList(records));
            }
        } catch (DataAccessException e) {
            showError("Unable to load migration history. Please try again later.");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        noDataLabel.setVisible(false);
        timelineTable.setItems(FXCollections.observableArrayList());
    }

    // =====================================================================
    // Navigation
    // =====================================================================

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/researcher-dashboard.fxml"));
            Parent root = loader.load();

            ResearcherDashboardController controller = loader.getController();
            if (currentUser != null) {
                controller.setUser(currentUser);
            }

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - RESEARCHER");

        } catch (IOException e) {
            errorLabel.setText("Unable to return to the dashboard. Please try again later.");
        }
    }
}
