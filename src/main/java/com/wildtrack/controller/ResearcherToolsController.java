package com.wildtrack.controller;

import com.wildtrack.dao.EnvironmentalDataDAO;
import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SqliteEnvironmentalDataDAO;
import com.wildtrack.dao.SqliteMigrationRecordDAO;
import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.CorrelatedRow;
import com.wildtrack.model.EnvironmentalData;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.User;
import com.wildtrack.service.ResearchRecordFilter;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 *  Controller for the Researcher Tools Screen.
 */

public class ResearcherToolsController {

    private User currentUser;
    @FXML private BorderPane rootPane;
    @FXML private NavBarController navBarController;

    public void setCurrentUser(User user){
        this.currentUser = user;
        if (user.getRole() != User.Role.RESEARCHER && user.getRole() != User.Role.ADMIN) {
            //Block Access to Page -- Acts as Guard Clause
            denyEntry();
            return;
        }
        navBarController.setUser(user, "Tools");
    }

    //Sends explorer back to dashboard if they incorrectly access page
    private void denyEntry(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            errorLabel.setText("Unauthorised access. Returning to login screen!");
        }
    }

    @FXML private Hyperlink backButton;
    @FXML private Label errorLabel;

    //Populate combobox dropdown with possible species from database
    @FXML private ComboBox<MigrationRecordDAO.SpeciesOption> speciesDropdown;
    @FXML private ComboBox<String> environmentalTypeDropdown;
    @FXML private ComboBox<String> regionDropdown;
    @FXML private ComboBox<String> yearDropdown;
    private boolean populatingFilters = false;
    private MigrationRecordDAO migrationRecordDAO;
    private EnvironmentalDataDAO environmentalDataDAO;


    @FXML private TableView<CorrelatedRow> correlatedTable;
    @FXML private TableColumn<CorrelatedRow, String> regionColumn;
    @FXML private TableColumn<CorrelatedRow, String> migrationDateColumn;
    @FXML private TableColumn<CorrelatedRow, String> environmentalDateColumn;
    @FXML private TableColumn<CorrelatedRow, Double> valueColumn;
    @FXML private TableColumn<CorrelatedRow, String> unitColumn;

    @FXML
    public void initialize() {


        //Adds connections to database
        ConnectionProvider connectionProvider = DatabaseConnection.getInstance();
        migrationRecordDAO = new SqliteMigrationRecordDAO(connectionProvider);
        environmentalDataDAO = new SqliteEnvironmentalDataDAO(connectionProvider);

        //Add dropdown options from database
        List<MigrationRecordDAO.SpeciesOption> speciesOptions = migrationRecordDAO.findActiveSpeciesOptions();
        speciesDropdown.getItems().addAll(speciesOptions);
        environmentalTypeDropdown.getItems().addAll("rainfall", "temperature");
        regionDropdown.getItems().add("All regions");
        yearDropdown.getItems().addAll("All years", "2023", "2024");

        regionDropdown.setValue("All regions");
        yearDropdown.setValue("All years");

        //Event check for dropdown selection
        environmentalTypeDropdown.setOnAction(event -> checkUpdateTable());
        speciesDropdown.setOnAction(event -> {
            checkRegionOptions();
            checkUpdateTable();
        });
        regionDropdown.setOnAction(event -> checkUpdateTable());
        yearDropdown.setOnAction(event -> checkUpdateTable());

        regionColumn.setCellValueFactory(new PropertyValueFactory<>("region"));
        migrationDateColumn.setCellValueFactory(new PropertyValueFactory<>("migrationDate"));
        environmentalDateColumn.setCellValueFactory(new PropertyValueFactory<>("environmentalDataDate"));
        valueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        unitColumn.setCellValueFactory(new PropertyValueFactory<>("unit"));
    }

    //Check what regions are available when a new species is selected for region dropdown
    private void checkRegionOptions(){
        MigrationRecordDAO.SpeciesOption species = speciesDropdown.getValue();
        if (species == null) {
            return;
        }

        List<String> regions = migrationRecordDAO.findBySpeciesId(species.getSpeciesId()).stream()
                .map(MigrationRecord::getRegion).distinct().sorted().toList();

        List<String> options = new ArrayList<>();
        options.add("All regions");
        options.addAll(regions);

        populatingFilters = true;
        // Stops region dropdown from being empty after species change
        try {
            regionDropdown.getSelectionModel().clearSelection();   // clear currently selected option from dropdown
            regionDropdown.setItems(FXCollections.observableArrayList(options));
            regionDropdown.getSelectionModel().selectFirst();      // select index 0 which is always "All Regions"
        } finally {
            populatingFilters = false;                             // always reset the flag to stop the DAO from keeping this on forever
        }
    }

    //Check that both dropdowns are selected to trigger table updating
    private void checkUpdateTable(){
        if (populatingFilters) return;
        MigrationRecordDAO.SpeciesOption selectedSpecies = speciesDropdown.getValue();
        String selectedType = environmentalTypeDropdown.getValue();

        if (selectedSpecies == null || selectedType == null) {
            return;
        }

        updateTable(selectedSpecies, selectedType);
    }

    //Actual function to implement changes to table
    private void updateTable(MigrationRecordDAO.SpeciesOption selectedSpecies, String selectedType){
        List<MigrationRecord> records = migrationRecordDAO.findBySpeciesId(selectedSpecies.getSpeciesId());
        List<MigrationRecord> filtered = ResearchRecordFilter.filter(records, regionDropdown.getValue(), yearDropdown.getValue());

        List<String> regions = filtered.stream().map(MigrationRecord::getRegion).distinct().toList();

        List<EnvironmentalData> allEnvData = environmentalDataDAO.findByRegions(regions);
        List<EnvironmentalData> filteredByType = allEnvData.stream().filter(e -> e.getVariableType().equalsIgnoreCase(selectedType)).toList();

        List<CorrelatedRow> relevantData = findRelevantEnvironmentalData(filtered, filteredByType);

        //Once relevant data is found, it can be posted to table
        if (relevantData.isEmpty()) {
            showNoRelevantInformation();
        } else {
            displayCorrelationTable(relevantData);
        }
    }

    //Input for current time scope on days either side of migration movement compared to environmental data
    private static final int TIME_SCOPE = 30;

    private List<CorrelatedRow> findRelevantEnvironmentalData(List<MigrationRecord> migrationRecords, List<EnvironmentalData> allEnvData) {

        List<CorrelatedRow> relevant = new ArrayList<>();

        for (EnvironmentalData env : allEnvData) {
            for (MigrationRecord record : migrationRecords) {
                boolean sameRegion = env.getRegion().equalsIgnoreCase(record.getRegion());
                boolean datesClose = env.getParsedDate() != null && record.getParsedDate() != null
                        && Math.abs(ChronoUnit.DAYS.between(env.getParsedDate(), record.getParsedDate())) <= TIME_SCOPE;

                if (sameRegion && datesClose) {
                    relevant.add(new CorrelatedRow(
                            env.getRegion(), record.getRecordDate(), env.getRecordedDate(),env.getValue(), env.getUnit()
                    ));
                    break;
                }
            }
        }
        return relevant;
    }

    private void showNoRelevantInformation(){
        correlatedTable.setItems(FXCollections.emptyObservableList());
        correlatedTable.setPlaceholder(new Label("No relevant information found for this selection."));
    }

    private void displayCorrelationTable(List<CorrelatedRow> rows) {
        correlatedTable.setItems(FXCollections.observableArrayList(rows));
    }

    //Navigation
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
            stage.getScene().setRoot(root);
            stage.setTitle("WildTrack - RESEARCHER");

        } catch (IOException e) {
            errorLabel.setText("Unable to return to the dashboard. Please try again later.");
        }
    }
}
