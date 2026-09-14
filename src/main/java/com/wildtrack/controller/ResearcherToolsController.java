package com.wildtrack.controller;

import com.wildtrack.dao.EnvironmentalDataDAO;
import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.SqliteEnvironmentalDataDAO;
import com.wildtrack.dao.SqliteMigrationRecordDAO;
import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.EnvironmentalData;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *  Controller for the Researcher Tools Screen.
 */

public class ResearcherToolsController {

    private User currentUser;
    @FXML private BorderPane rootPane;

    public void setCurrentUser(User user){
        this.currentUser = user;
        if (user.getRole() != User.Role.RESEARCHER && user.getRole() != User.Role.ADMIN) {
            //Block Access to Page -- Acts as Guard Clause
            denyEntry();
        }
    }

    //Sends explorer back to dashboard if they incorrectly access page
    private void denyEntry(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/explorer-dashboard.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Populate combobox dropdown with possible species from database
    @FXML private ComboBox<MigrationRecordDAO.SpeciesOption> speciesDropdown;
    private MigrationRecordDAO migrationRecordDAO;
    private EnvironmentalDataDAO environmentalDataDAO;

    @FXML
    StackPane mapContainer;
    @FXML private Pane dotOverlay;
    @FXML private ImageView worldMapImage;


    @FXML
    public void initialize() {

        //Import Image from database
        InputStream imageStream = getClass().getResourceAsStream("/com/wildtrack/images/equirectangular-earth.jpg");

        if (imageStream != null) {
            Image mapImage = new Image(imageStream);

            // Assign the image to your FXML ImageView
            worldMapImage.setImage(mapImage);
        } else {
            System.err.println("Error: Could not find the world map image resource!");
        }

        //Adds connections to database
        ConnectionProvider connectionProvider = DatabaseConnection.getInstance();
        migrationRecordDAO = new SqliteMigrationRecordDAO(connectionProvider);
        environmentalDataDAO = new SqliteEnvironmentalDataDAO(connectionProvider);

        List<MigrationRecordDAO.SpeciesOption> options = migrationRecordDAO.findActiveSpeciesOptions();
        speciesDropdown.getItems().addAll(options);

        speciesDropdown.setOnAction(event -> {
            MigrationRecordDAO.SpeciesOption selected = speciesDropdown.getValue();
            if (selected != null) {
                onSpeciesSelected(selected);
            }
        });
    }

    //On species selection ==> trigger a list of migration records & relevant environmental data
    private void onSpeciesSelected(MigrationRecordDAO.SpeciesOption selected) {
        List<MigrationRecord> records = migrationRecordDAO.findBySpeciesId(selected.getSpeciesId());
        updateMapWithMigrationData(records);

        List<String> regions = records.stream()
                .map(MigrationRecord::getRegion)
                .distinct()
                .collect(Collectors.toList());

        List<EnvironmentalData> allEnvData = environmentalDataDAO.findByRegions(regions);
        List<EnvironmentalData> relevantEnvData = findRelevantEnvironmentalData(records, allEnvData);

        populateAlerts(relevantEnvData);
    }

    //Add dot points to map
    private void updateMapWithMigrationData(List<MigrationRecord> records) {
        dotOverlay.getChildren().clear();

        double imgWidth = worldMapImage.getFitWidth();
        double imgHeight = worldMapImage.getFitHeight();

        List<double[]> points = new ArrayList<>();
        for (MigrationRecord r : records) {
            double[] xy = convertToXY(r.getLatitude(), r.getLongitude(), imgWidth, imgHeight);
            points.add(xy);

            Circle dot = new Circle(xy[0], xy[1], 4);
            dot.setFill(Color.RED);
            dotOverlay.getChildren().add(dot);
        }

        // Connect the dots in order to show the path
        for (int i = 0; i < points.size() - 1; i++) {
            Line line = new Line(points.get(i)[0], points.get(i)[1], points.get(i+1)[0], points.get(i+1)[1]);
            line.setStroke(Color.RED);
            line.setStrokeWidth(2);
            dotOverlay.getChildren().add(line);
        }
    }

    // The math used to convert latitude and longitude to size of map
    private double[] convertToXY(double latitude, double longitude, double imageWidth, double imageHeight) {
        double x = (longitude + 180) / 360 * imageWidth;
        double y = (90 - latitude) / 180 * imageHeight;
        return new double[]{x, y};
    }

    // Checks that alert matches the region and within DATE window
    private static final int DATE_WINDOW_DAYS = 30;

    private List<EnvironmentalData> findRelevantEnvironmentalData(
            List<MigrationRecord> migrationRecords, List<EnvironmentalData> allEnvData) {

        List<EnvironmentalData> relevant = new ArrayList<>();

        for (EnvironmentalData env : allEnvData) {
            for (MigrationRecord record : migrationRecords) {
                boolean sameRegion = env.getRegion().equalsIgnoreCase(record.getRegion());
                boolean datesClose = env.getParsedDate() != null && record.getParsedDate() != null
                        && Math.abs(ChronoUnit.DAYS.between(env.getParsedDate(), record.getParsedDate())) <= DATE_WINDOW_DAYS;

                if (sameRegion && datesClose) {
                    relevant.add(env);
                    break; // no need to check other migration records once matched
                }
            }
        }
        return relevant;
    }

    //populate relevant alerts into the box
    @FXML private VBox alertsList;

    private void populateAlerts(List<EnvironmentalData> envData) {
        alertsList.getChildren().clear();

        if (envData.isEmpty()) {
            Label none = new Label("No environmental alerts for this species.");
            none.getStyleClass().add("field-label");
            alertsList.getChildren().add(none);
            return;
        }

        for (EnvironmentalData env : envData) {
            String text = String.format("%s — %s: %.1f %s (%s)",
                    env.getRegion(), env.getVariableType(), env.getValue(), env.getUnit(), env.getRecordedDate());

            Label label = new Label(text);
            label.getStyleClass().add("field-label");
            alertsList.getChildren().add(label);
        }
    }
}
