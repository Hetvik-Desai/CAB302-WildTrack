package com.wildtrack.controller;

import com.wildtrack.model.User;
import com.wildtrack.service.UserService;

import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.io.IOException;

/**
 * Controller for UserManagementView.fxml.
 * Author: M5 (Hetvik)
 *
 * Load and display every registered user with their current role
 * Let an Admin change a user's role via a dropdown + Save button
 * Refuse the action (with an inline message) if the service layer
 * rejects it - e.g. the caller is not actually an Admin, or the
 * chosen role is invalid
 *
 * This controller does NOT decide who is allowed to change roles.
 * That enforcement lives in {@link UserService#assignRole}, on purpose -
 * a UI-only check could be bypassed by anything that calls the service
 * directly. This class just displays whatever the service tells it.
 */
public class UserManagementController {

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, String> usernameColumn;

    @FXML
    private TableColumn<User, String> roleColumn;

    @FXML
    private TableColumn<User, Void> actionsColumn;

    @FXML
    private Button backButton;

    @FXML
    private Label accessMessage;

    /** Business-logic layer - never talk to the DAO directly from here. */
    private final UserService userService = new UserService();

    /**
     * The Admin currently logged in and viewing this screen. Must be
     * injected by whichever screen navigates here (the Admin dashboard),
     * via {@link #setCurrentUser(User)} - this controller has no way of
     * knowing who is logged in on its own.
     */
    private User currentUser;


    @FXML
    public void initialize() {
        setUpUsernameAndRoleColumns();
        setUpActionsColumn();
    }

    /**
     * Injected by the navigating screen (e.g. AdminDashboardController)
     * right after this screen is loaded. Triggers the actual data load,
     * since we now know who is viewing the table.
     *
     * @param admin the logged-in Admin
     */
    public void setCurrentUser(User admin) {
        // This is a second safety check. Even if another controller tries to
        // open this view directly, non-Admins must not see the user list or
        // receive role-assignment controls.
        if (admin == null || admin.getRole() != User.Role.ADMIN) {
            currentUser = null;
            userTable.setItems(FXCollections.observableArrayList());
            userTable.setDisable(true);
            backButton.setDisable(true);
            accessMessage.setText("Access denied. User management is for Admins only.");
            accessMessage.setVisible(true);
            accessMessage.setManaged(true);
            return;
        }

        this.currentUser = admin;
        userTable.setDisable(false);
        backButton.setDisable(false);
        accessMessage.setVisible(false);
        accessMessage.setManaged(false);
        loadUsers();
    }

    /**
     * Pulls every user from the service layer and populates the table.
     * Safe to call again later if you want a manual refresh button.
     */
    private void loadUsers() {
        ObservableList<User> users = FXCollections.observableArrayList(userService.getAllUsers());
        userTable.setItems(users);
    }

    /**
     * Wires the two plain-text columns. PropertyValueFactory looks for a
     * getUsername()/getRole() method on User via reflection, matching the
     * String passed in - this only works because Model check
     */
    private void setUpUsernameAndRoleColumns() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
    }


    private void setUpActionsColumn() {
        Callback<TableColumn<User, Void>, TableCell<User, Void>> cellFactory =
                column -> new ActionsCell();
        actionsColumn.setCellFactory(cellFactory);
    }

    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/wildtrack/fxml/admin-dashboard.fxml"));
            Parent root = loader.load();

            AdminDashboardController controller = loader.getController();
            controller.setUser(currentUser);

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("WildTrack - ADMIN");
        } catch (IOException e) {
            // Keep the user on this screen if the dashboard cannot be reloaded.
        }
    }

    /**
     * One "row's worth" of Actions-column UI: a role ComboBox, a Save
     * button, and an error Label - stacked in a VBox so a failure message
     * can appear directly under the row that caused it.
     */
    private class ActionsCell extends TableCell<User, Void> {

        private final ComboBox<String> roleComboBox = new ComboBox<>(
                FXCollections.observableArrayList("EXPLORER", "RESEARCHER", "ADMIN"));
        private final Button saveButton = new Button("Save");
        private final Label errorLabel = new Label();
        private final VBox container = new VBox(4);

        /**
         * Guards against the ComboBox's own change-listener firing when
         * We programmatically reset its selection (e.g. when this cell
         * gets recycled for a different row).
         */
        private boolean isProgrammaticChange = false;

        ActionsCell() {
            saveButton.setDisable(true);
            errorLabel.setStyle("-fx-text-fill: #d85a30; -fx-font-size: 10px;");
            errorLabel.setVisible(false);
            errorLabel.setManaged(false); // don't reserve layout space when hidden

            javafx.scene.layout.HBox controlsRow = new javafx.scene.layout.HBox(8, roleComboBox, saveButton);
            container.getChildren().addAll(controlsRow, errorLabel);

            // Enable/disable Save purely based on whether the dropdown's
            // current selection differs from the role the row started with.
            ChangeListener<String> selectionListener = (obs, oldVal, newVal) -> {
                if (isProgrammaticChange) {
                    return; // ignore selections WE triggered, not the Admin
                }
                User rowUser = getTableRow() == null ? null : getTableRow().getItem();
                if (rowUser == null) {
                    return;
                }
                boolean changed = !newVal.equals(rowUser.getRole().name());
                saveButton.setDisable(!changed);
                errorLabel.setVisible(false);
                errorLabel.setManaged(false);
            };
            roleComboBox.valueProperty().addListener(selectionListener);

            saveButton.setOnAction(event -> handleSave());
        }

        private void handleSave() {
            User rowUser = getTableRow() == null ? null : getTableRow().getItem();
            if (rowUser == null) {
                return;
            }

            String newRole = roleComboBox.getValue();
            User.Role newRoleEnum = User.Role.valueOf(newRole);
            boolean success = userService.assignRole(currentUser, rowUser.getUserId(), newRoleEnum);

            if (success) {
                // Reflect the change immediately without a
                // full table reload - update the model object in place and
                // re-trigger a table refresh so the Role column updates too.
                rowUser.setRole(newRoleEnum);
                userTable.refresh();
                saveButton.setDisable(true);
                errorLabel.setVisible(false);
                errorLabel.setManaged(false);
            } else {
                errorLabel.setText("Unable to update role.");
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
            }
        }

        /**
         * Called by JavaFX whenever this cell needs to (re)draw - including
         * every time it is recycled for a different row while scrolling.
         *
         * @param item  always null here, since this column's type is Void
         * @param empty true if this cell does not correspond to a real row
         *              (e.g. blank space below the last row)
         */
        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);

            if (empty) {
                setGraphic(null);
                return;
            }

            User rowUser = getTableRow().getItem();
            if (rowUser == null) {
                setGraphic(null);
                return;
            }

            // Reset the cell to reflect This row's data, without letting
            // the reset itself look like an Admin-initiated change.
            isProgrammaticChange = true;
            roleComboBox.setValue(rowUser.getRole().name());
            isProgrammaticChange = false;

            saveButton.setDisable(true);
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);

            setGraphic(container);
        }
    }
}
