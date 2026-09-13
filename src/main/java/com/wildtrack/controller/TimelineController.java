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
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import javafx.scene.control.Hyperlink;

import java.io.IOException;
import java.util.List;

/**
 * Controller for the migration timeline screen (timeline.fxml).
 * US-R09: lets a Researcher pick a species and see its migration history as a route diagram, in date order.
 * The diagram plots real latitude/longitude scaled to fit - it is a styled diagram, not a real map.
 * Pattern-change alerts (US-R10/US-R11) will be added in later sprint.
 */
public class TimelineController {

    // =====================================================================
    // FXML-injected fields
    // =====================================================================

    @FXML private ComboBox<SpeciesOption> speciesComboBox;
    @FXML private Pane routePane;
    @FXML private Label noDataLabel;   // shown when a species has zero migration records
    @FXML private Label errorLabel;    // shown when a database call fails
    @FXML private Label userRoleLabel;
    @FXML private Hyperlink backButton;

    private static final Color ROUTE_COLOR = Color.web("#4FA8D8");
    private static final double MARKER_RADIUS = 7;
    private static final double DIAGRAM_MARGIN = 40;

    // Not final - tests can swap this out for a fake.
    private MigrationRecordDAO migrationRecordDAO = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());

    // Carried over from the dashboard so the Back button can return to it with the user still "logged in" (no re-fetching from the DB).
    private User currentUser;

    /** Package-private on purpose - only TimelineControllerTest needs this. */
    void setMigrationRecordDAO(MigrationRecordDAO migrationRecordDAO) {
        this.migrationRecordDAO = migrationRecordDAO;
    }

    /** Called by whoever navigates here, so the Back button knows who to return to. */
    public void setUser(User user) {
        this.currentUser = user;
        userRoleLabel.setText(user.getRole().name());
    }

    // =====================================================================
    // Setup
    // =====================================================================

    @FXML
    public void initialize() {
        // Redraw the diagram whenever the pane is resized, so it always fits its container.
        routePane.widthProperty().addListener((obs, oldVal, newVal) -> redrawCurrentSelection());
        routePane.heightProperty().addListener((obs, oldVal, newVal) -> redrawCurrentSelection());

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
                // US-S04: missing data is shown as an explicit message, never as a blank diagram.
                routePane.getChildren().clear();
                noDataLabel.setText("No migration data available for " + species.getCommonName() + ".");
                noDataLabel.setVisible(true);
            } else {
                noDataLabel.setVisible(false);
                drawRoute(records);
            }
        } catch (DataAccessException e) {
            showError("Unable to load migration history. Please try again later.");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        noDataLabel.setVisible(false);
        routePane.getChildren().clear();
    }

    /** Redraws whichever species is currently selected - used when the pane is resized. */
    private void redrawCurrentSelection() {
        SpeciesOption selected = speciesComboBox.getSelectionModel().getSelectedItem();
        if (selected != null) {
            loadTimelineFor(selected);
        }
    }

    // =====================================================================
    // Route diagram
    // =====================================================================

    /**
     * Plots each record's latitude/longitude, scaled to fit the pane, and connects them with dashed lines in date order.
     * The last point (the most recent record) is drawn larger to mark the current position.
     */
    private void drawRoute(List<MigrationRecord> records) {
        routePane.getChildren().clear();

        double width = routePane.getWidth();
        double height = routePane.getHeight();
        if (width <= 0 || height <= 0) {
            return; // Not laid out yet - the resize listener will trigger a redraw once it is.
        }

        double minLat = records.stream().mapToDouble(MigrationRecord::getLatitude).min().orElse(0);
        double maxLat = records.stream().mapToDouble(MigrationRecord::getLatitude).max().orElse(0);
        double minLon = records.stream().mapToDouble(MigrationRecord::getLongitude).min().orElse(0);
        double maxLon = records.stream().mapToDouble(MigrationRecord::getLongitude).max().orElse(0);

        double[] xPoints = new double[records.size()];
        double[] yPoints = new double[records.size()];

        for (int i = 0; i < records.size(); i++) {
            MigrationRecord record = records.get(i);
            xPoints[i] = scale(record.getLongitude(), minLon, maxLon, DIAGRAM_MARGIN, width - DIAGRAM_MARGIN);
            // Latitude is inverted because screen y grows downward while latitude increases upward.
            yPoints[i] = scale(record.getLatitude(), minLat, maxLat, height - DIAGRAM_MARGIN, DIAGRAM_MARGIN);
        }

        // Dashed connecting lines, drawn first so markers sit on top.
        for (int i = 0; i < records.size() - 1; i++) {
            Line line = new Line(xPoints[i], yPoints[i], xPoints[i + 1], yPoints[i + 1]);
            line.setStroke(ROUTE_COLOR);
            line.setStrokeWidth(2);
            line.getStrokeDashArray().addAll(6.0, 6.0);
            routePane.getChildren().add(line);
        }

        // Waypoint markers - hollow circles, with the most recent point drawn larger and filled.
        for (int i = 0; i < records.size(); i++) {
            boolean isLatest = (i == records.size() - 1);
            Circle marker = new Circle(xPoints[i], yPoints[i], isLatest ? MARKER_RADIUS + 3 : MARKER_RADIUS);
            marker.setStroke(ROUTE_COLOR);
            marker.setStrokeWidth(2);
            marker.setFill(isLatest ? ROUTE_COLOR : Color.WHITE);
            routePane.getChildren().add(marker);
        }
    }

    /** Linearly maps a value from one range to another. Falls back to the range's midpoint if the source range is zero. */
    private double scale(double value, double sourceMin, double sourceMax, double targetMin, double targetMax) {
        if (sourceMax - sourceMin == 0) {
            return (targetMin + targetMax) / 2;
        }
        return targetMin + (value - sourceMin) / (sourceMax - sourceMin) * (targetMax - targetMin);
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