package com.wildtrack.controller;

import com.wildtrack.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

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
}
