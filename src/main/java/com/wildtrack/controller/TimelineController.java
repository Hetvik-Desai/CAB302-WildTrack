package com.wildtrack.controller;

import com.wildtrack.dao.DataAccessException;
import com.wildtrack.dao.MigrationRecordDAO;
import com.wildtrack.dao.MigrationRecordDAO.SpeciesOption;
import com.wildtrack.dao.SqliteMigrationRecordDAO;
import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.model.MigrationAlert;
import com.wildtrack.model.MigrationRecord;
import com.wildtrack.model.User;
import com.wildtrack.service.MigrationPatternAnalyzer;
import com.wildtrack.service.WaypointNavigator;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.List;

/**
 * Controller for the migration timeline screen (timeline.fxml).
 * US-R09: lets a Researcher pick a species and see its migration history as a route diagram, in date order.
 * A scrub slider and Play button step through the species' waypoints one at a time - not a
 * continuous animation, since the data itself is a set of discrete recorded sightings, not a GPS trail.
 * US-R10/US-R11: the Pattern Alerts panel below shows notable changes for whichever species
 * is currently selected, worked out by MigrationPatternAnalyzer.
 * The diagram plots real latitude/longitude scaled to fit - it is a styled diagram, not a real map.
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
    @FXML private ScrollPane scrollPane;
    @FXML private VBox alertsListContainer;
    @FXML private Label noAlertsLabel;
    @FXML private Slider waypointSlider;
    @FXML private Button playButton;
    @FXML private Label selectedWaypointLabel;

    private static final Color ROUTE_COLOR = Color.web("#4FA8D8");
    private static final double MARKER_RADIUS = 7;
    private static final double DIAGRAM_MARGIN = 40;
    private static final Duration PLAYBACK_STEP_DELAY = Duration.seconds(1.2);

    // Not final - tests can swap these out for fakes.
    private MigrationRecordDAO migrationRecordDAO = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());
    private MigrationPatternAnalyzer analyzer = new MigrationPatternAnalyzer();

    // Carried over from the dashboard so the Back button can return to it with the user still "logged in" (no re-fetching from the DB).
    private User currentUser;

    // Scrub bar state - kept in sync with whichever species is currently loaded.
    private List<MigrationRecord> currentRecords = List.of();
    private WaypointNavigator waypointNavigator = new WaypointNavigator(0);
    private Timeline playbackTimeline;
    private boolean isPlaying = false;

    /** Package-private on purpose - only TimelineControllerTest needs this. */
    void setMigrationRecordDAO(MigrationRecordDAO migrationRecordDAO) {
        this.migrationRecordDAO = migrationRecordDAO;
    }

    /** Package-private on purpose - only TimelineControllerTest needs this. */
    void setAnalyzer(MigrationPatternAnalyzer analyzer) {
        this.analyzer = analyzer;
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

        // Dragging the slider (or Play moving it) picks a different waypoint to highlight.
        waypointSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int index = waypointNavigator.clampIndex(newVal.intValue());
            selectWaypoint(index);
        });

        // Listener must be attached BEFORE loadSpeciesOptions() runs - it calls selectFirst()
        // internally, and if nothing is listening yet, that first auto-selection is silently
        // ignored: the dropdown shows a species selected, but nothing ever gets drawn for it.
        speciesComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadTimelineFor(newVal);
            }
        });

        loadSpeciesOptions();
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
        stopPlayback(); // switching species mid-replay would be confusing - always stop first.

        try {
            List<MigrationRecord> records = migrationRecordDAO.findBySpeciesId(species.getSpeciesId());
            currentRecords = records;
            waypointNavigator = new WaypointNavigator(records.size());

            if (records.isEmpty()) {
                // US-S04: missing data is shown as an explicit message, never as a blank diagram.
                routePane.getChildren().clear();
                noDataLabel.setText("No migration data available for " + species.getCommonName() + ".");
                noDataLabel.setVisible(true);
                setScrubBarEnabled(false);
                selectedWaypointLabel.setText("");
            } else {
                noDataLabel.setVisible(false);
                setScrubBarEnabled(records.size() > 1);

                // Default to the most recent waypoint - matches how the diagram used to
                // always highlight the latest record before the scrub bar existed.
                waypointSlider.setMin(0);
                waypointSlider.setMax(waypointNavigator.getMaxIndex());
                waypointSlider.setValue(waypointNavigator.getMaxIndex());
                selectWaypoint(waypointNavigator.getMaxIndex());
            }

            // Alerts are worked out fresh every time - same records we used for the diagram,
            // so there's no risk of the two conflicting each other.
            List<MigrationAlert> alerts = analyzer.analyze(species.getSpeciesId(), species.getCommonName(), records);
            renderAlerts(alerts);

        } catch (DataAccessException e) {
            showError("Unable to load migration history. Please try again later.");
        }
    }

    /** Selects a species by id in the dropdown - kept from before in case another screen wants to link here later. */
    public void selectSpecies(int speciesId) {
        for (SpeciesOption option : speciesComboBox.getItems()) {
            if (option.getSpeciesId() == speciesId) {
                speciesComboBox.getSelectionModel().select(option);
                return;
            }
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        noDataLabel.setVisible(false);
        routePane.getChildren().clear();
        renderAlerts(List.of());
        currentRecords = List.of();
        waypointNavigator = new WaypointNavigator(0);
        setScrubBarEnabled(false);
        selectedWaypointLabel.setText("");
        stopPlayback();
    }

    /** Redraws whichever waypoint is currently selected - used when the pane is resized. */
    private void redrawCurrentSelection() {
        if (!currentRecords.isEmpty()) {
            int index = waypointNavigator.clampIndex((int) waypointSlider.getValue());
            drawRoute(currentRecords, index);
        }
    }

    private void setScrubBarEnabled(boolean enabled) {
        waypointSlider.setDisable(!enabled);
        playButton.setDisable(!enabled);
    }

    // =====================================================================
    // Scrub bar / Play button (waypoint-by-waypoint, not a continuous animation)
    // =====================================================================

    /** Highlights one waypoint on the diagram and shows its date/region underneath the slider. */
    private void selectWaypoint(int index) {
        if (currentRecords.isEmpty()) {
            return;
        }
        drawRoute(currentRecords, index);

        MigrationRecord selected = currentRecords.get(index);
        selectedWaypointLabel.setText(selected.getDisplayDate() + " · " + selected.getRegion());
    }

    /** Runs when the Play button is clicked - starts or stops the waypoint-by-waypoint replay. */
    @FXML
    private void handlePlayPause() {
        if (currentRecords.size() <= 1) {
            return; // nothing meaningful to replay with 0 or 1 waypoints
        }

        if (isPlaying) {
            stopPlayback();
        } else {
            startPlayback();
        }
    }

    private void startPlayback() {
        isPlaying = true;
        playButton.setText("⏸");

        playbackTimeline = new Timeline(new KeyFrame(PLAYBACK_STEP_DELAY, event -> stepForward()));
        playbackTimeline.setCycleCount(Timeline.INDEFINITE);
        playbackTimeline.play();
    }

    private void stepForward() {
        int currentIndex = waypointNavigator.clampIndex((int) waypointSlider.getValue());

        if (!waypointNavigator.hasNext(currentIndex)) {
            stopPlayback(); // reached the last waypoint - stop instead of looping forever
            return;
        }
        waypointSlider.setValue(waypointNavigator.nextIndex(currentIndex));
    }

    private void stopPlayback() {
        isPlaying = false;
        playButton.setText("▶");
        if (playbackTimeline != null) {
            playbackTimeline.stop();
        }
    }

    // =====================================================================
    // Route diagram
    // =====================================================================

    /**
     * Plots each record's latitude/longitude, scaled to fit the pane, and connects them with dashed lines in date order.
     * The waypoint at selectedIndex is drawn larger and filled to mark it as the "current" one.
     */
    private void drawRoute(List<MigrationRecord> records, int selectedIndex) {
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

        // Waypoint markers - hollow circles, with the currently selected one drawn larger and filled.
        for (int i = 0; i < records.size(); i++) {
            boolean isSelected = (i == selectedIndex);
            Circle marker = new Circle(xPoints[i], yPoints[i], isSelected ? MARKER_RADIUS + 3 : MARKER_RADIUS);
            marker.setStroke(ROUTE_COLOR);
            marker.setStrokeWidth(2);
            marker.setFill(isSelected ? ROUTE_COLOR : Color.WHITE);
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
    // Pattern Alerts panel
    // =====================================================================

    /** Clears and rebuilds the alerts panel for whichever species was just loaded. */
    private void renderAlerts(List<MigrationAlert> alerts) {
        alertsListContainer.getChildren().clear();
        noAlertsLabel.setVisible(alerts.isEmpty());

        for (MigrationAlert alert : alerts) {
            alertsListContainer.getChildren().add(buildAlertRow(alert));
        }
    }

    /** Builds one alert row: type + explanation on the left, a "View on map" link on the right. */
    private HBox buildAlertRow(MigrationAlert alert) {
        Label titleLabel = new Label(alert.getAlertTypeLabel());
        titleLabel.getStyleClass().add("field-label");

        Label subtitleLabel = new Label(alert.getMessage());
        subtitleLabel.getStyleClass().add("helper-text");
        subtitleLabel.setWrapText(true);

        VBox textBox = new VBox(2, titleLabel, subtitleLabel);

        Hyperlink viewOnMapLink = new Hyperlink("View on map");
        viewOnMapLink.getStyleClass().add("signup-link");
        // Simple for now: just makes sure the route diagram above is scrolled into view.
        // Can be upgraded later to jump into M1's interactive map, once that's confirmed with the team.
        viewOnMapLink.setOnAction(e -> scrollToRouteDiagram());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(12, textBox, spacer, viewOnMapLink);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void scrollToRouteDiagram() {
        if (scrollPane != null) {
            scrollPane.setVvalue(0);
        }
    }

    // =====================================================================
    // Navigation
    // =====================================================================

    @FXML
    private void handleBack() {
        stopPlayback(); // don't leave a Timeline running against a screen the user has left

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/wildtrack/fxml/researcher-dashboard.fxml"));
            Parent root = loader.load();

            ResearcherDashboardController controller = loader.getController();
            if (currentUser != null) {
                controller.setUser(currentUser);
            }

            Stage stage = (Stage) backButton.getScene().getWindow();
            Scene currentScene = stage.getScene();
            if (currentScene != null) {
                currentScene.setRoot(root);
            } else {
                stage.setScene(new Scene(root, 900, 600));
            }
            stage.setTitle("WildTrack - RESEARCHER");

        } catch (IOException e) {
            errorLabel.setText("Unable to return to the dashboard. Please try again later.");
        }
    }
}