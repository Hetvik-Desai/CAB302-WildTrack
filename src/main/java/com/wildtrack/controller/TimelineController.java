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
 * Timeline screen for researchers.
 * Shows a species' migration route as a diagram, with a slider and Play button to step through it.
 * Also shows pattern alerts for the selected species.
 * The diagram is scaled from latitude/longitude. It is not a real map.
 */
public class TimelineController {

    // FXML fields linked to the timeline screen.
    @FXML private ComboBox<SpeciesOption> speciesComboBox;
    @FXML private Pane routePane;   // where the route diagram is drawn.
    @FXML private Label noDataLabel;
    @FXML private Label errorLabel;
    @FXML private NavBarController navBarController;
    @FXML private Hyperlink backButton;
    @FXML private ScrollPane scrollPane;
    @FXML private VBox alertsListContainer;   // holds the alert rows.
    @FXML private Label noAlertsLabel;
    @FXML private Slider waypointSlider;    // picks which waypoint is highlighted.
    @FXML private Button playButton;
    @FXML private Label selectedWaypointLabel;   // shows the date and region of that waypoint.

    // settings for how the diagram looks and how fast Play moves.
    private static final Color ROUTE_COLOR = Color.web("#4FA8D8");
    private static final double MARKER_RADIUS = 7;
    private static final double DIAGRAM_MARGIN = 40;
    private static final Duration PLAYBACK_STEP_DELAY = Duration.seconds(1.2);

    private MigrationRecordDAO migrationRecordDAO = new SqliteMigrationRecordDAO(DatabaseConnection.getInstance());
    private MigrationPatternAnalyzer analyzer = new MigrationPatternAnalyzer();

    private User currentUser;

    // data and state for the species currently shown.
    private List<MigrationRecord> currentRecords = List.of();
    private WaypointNavigator waypointNavigator = new WaypointNavigator(0);  // keeps the slider index valid.
    private Timeline playbackTimeline;   // runs the Play button.
    private boolean isPlaying = false;

    /** For tests only: swaps in a fake DAO. */
    void setMigrationRecordDAO(MigrationRecordDAO migrationRecordDAO) {
        this.migrationRecordDAO = migrationRecordDAO;
    }

    /** For tests only: swaps in a fake analyzer. */
    void setAnalyzer(MigrationPatternAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    /** Saves the logged-in user and sets up the nav bar. The user is needed for the Back button. */
    public void setUser(User user) {
        this.currentUser = user;
        navBarController.setUser(user, "Migration History");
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

        // Listener must be attached BEFORE loadSpeciesOptions() runs - it calls selectFirst() internally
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

    // Fills the species dropdown from the database.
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

    // loads the migration records and alerts for the chosen species.
    private void loadTimelineFor(SpeciesOption species) {
        errorLabel.setText("");
        stopPlayback();  // stop any replay from the previous species.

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

                // Default to the most recent waypoint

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

    /** selects a species in the dropdown by its id. */
    public void selectSpecies(int speciesId) {
        for (SpeciesOption option : speciesComboBox.getItems()) {
            if (option.getSpeciesId() == speciesId) {
                speciesComboBox.getSelectionModel().select(option);
                return;
            }
        }
    }

    // shows an error message and clears the diagram, alerts and slider.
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

    /** redraws the diagram with the current waypoint (used when the pane is resized). */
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

    /** draws the diagram with this waypoint highlighted and shows its date and region. */
    private void selectWaypoint(int index) {
        if (currentRecords.isEmpty()) {
            return;
        }
        drawRoute(currentRecords, index);

        MigrationRecord selected = currentRecords.get(index);
        selectedWaypointLabel.setText(selected.getDisplayDate() + " · " + selected.getRegion());
    }

    /** runs when Play is clicked: starts or stops the replay. */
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

    // starts the replay: moves to the next waypoint.
    private void startPlayback() {
        isPlaying = true;
        playButton.setText("⏸");

        playbackTimeline = new Timeline(new KeyFrame(PLAYBACK_STEP_DELAY, event -> stepForward()));
        playbackTimeline.setCycleCount(Timeline.INDEFINITE);
        playbackTimeline.play();
    }

    // moves the slider forward one waypoint, or stops at the last one.
    private void stepForward() {
        int currentIndex = waypointNavigator.clampIndex((int) waypointSlider.getValue());

        if (!waypointNavigator.hasNext(currentIndex)) {
            stopPlayback(); // reached the last waypoint - stop instead of looping forever
            return;
        }
        waypointSlider.setValue(waypointNavigator.nextIndex(currentIndex));
    }

    // stops the replay and changes the button back to play.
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
     * draws the route: a circle for each waypoint, joined by dashed lines in date order.
     * The selected waypoint is bigger and filled in.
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

        // dashed connecting lines, drawn first so markers sit on top.
        for (int i = 0; i < records.size() - 1; i++) {
            Line line = new Line(xPoints[i], yPoints[i], xPoints[i + 1], yPoints[i + 1]);
            line.setStroke(ROUTE_COLOR);
            line.setStrokeWidth(2);
            line.getStrokeDashArray().addAll(6.0, 6.0);
            routePane.getChildren().add(line);
        }

        // waypoint markers - hollow circles, with the currently selected one drawn larger and filled.
        for (int i = 0; i < records.size(); i++) {
            boolean isSelected = (i == selectedIndex);
            Circle marker = new Circle(xPoints[i], yPoints[i], isSelected ? MARKER_RADIUS + 3 : MARKER_RADIUS);
            marker.setStroke(ROUTE_COLOR);
            marker.setStrokeWidth(2);
            marker.setFill(isSelected ? ROUTE_COLOR : Color.WHITE);
            routePane.getChildren().add(marker);
        }
    }

    /** converts a value from one range to another (e.g. a latitude to a screen position). */
    private double scale(double value, double sourceMin, double sourceMax, double targetMin, double targetMax) {
        if (sourceMax - sourceMin == 0) {
            return (targetMin + targetMax) / 2;
        }
        return targetMin + (value - sourceMin) / (sourceMax - sourceMin) * (targetMax - targetMin);
    }

    // =====================================================================
    // Pattern Alerts panel
    // =====================================================================

    /** clears the alerts panel and adds a row for each alert. */
    private void renderAlerts(List<MigrationAlert> alerts) {
        alertsListContainer.getChildren().clear();
        noAlertsLabel.setVisible(alerts.isEmpty());

        for (MigrationAlert alert : alerts) {
            alertsListContainer.getChildren().add(buildAlertRow(alert));
        }
    }

    /** builds one alert row: the title and message on the left, "View on map" on the right. */
    private HBox buildAlertRow(MigrationAlert alert) {
        Label titleLabel = new Label(alert.getAlertTypeLabel());
        titleLabel.getStyleClass().add("field-label");

        Label subtitleLabel = new Label(alert.getMessage());
        subtitleLabel.getStyleClass().add("helper-text");
        subtitleLabel.setWrapText(true);

        VBox textBox = new VBox(2, titleLabel, subtitleLabel);

        Hyperlink viewOnMapLink = new Hyperlink("View on map");
        viewOnMapLink.getStyleClass().add("signup-link");

        // Makes sure the route diagram above is scrolled into view.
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

    /** runs when Back is clicked: returns to the researcher dashboard. */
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
                stage.getScene().setRoot(root);
            }
            stage.setTitle("WildTrack - RESEARCHER");

        } catch (IOException e) {
            errorLabel.setText("Unable to return to the dashboard. Please try again later.");
        }
    }
}