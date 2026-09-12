package com.wildtrack;

import com.wildtrack.database.DatabaseConnection;
import com.wildtrack.controller.SpeciesProfileController;
import com.wildtrack.dao.SqliteSpeciesDAO;
import com.wildtrack.database.ConnectionProvider;
import com.wildtrack.service.SpeciesService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class TestSpeciesProfile extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/wildtrack/fxml/SpeciesProfile.fxml")
        );
        Parent root = loader.load();

        ConnectionProvider connectionProvider = DatabaseConnection.getInstance();        SqliteSpeciesDAO speciesDAO = new SqliteSpeciesDAO(connectionProvider);
        DatabaseConnection.getInstance().initializeSchema();
        SpeciesService speciesService = new SpeciesService(speciesDAO);

        SpeciesProfileController controller = loader.getController();
        controller.init(speciesService, 2);

        stage.setScene(new Scene(root, 900, 700));
        stage.setTitle("Species Profile - DB test");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}