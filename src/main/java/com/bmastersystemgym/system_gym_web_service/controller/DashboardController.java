package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.presentation.GymSystemFX;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import org.springframework.stereotype.Component;

import javafx.scene.Node;


import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DashboardController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    public void handleBtn(ActionEvent event) throws IOException {
        Node source = (Node) event.getSource();

        // Obtener el ID del nodo
        String nodeId = source.getId();

        switchPages(nodeId);

    }

    private void switchPages (String page) throws IOException{

        logger.info(page);

        String pageNew = "/templates/";
        switch (page) {
            case "btnCharts" -> pageNew=pageNew.concat("charts.fxml");
            case "btnUsers" -> pageNew=pageNew.concat("users.fxml");
            case "btnMemberships" -> pageNew=pageNew.concat("memberships.fxml");
            case "btnAttendances" -> pageNew=pageNew.concat("attendances.fxml");
            case "btnEmployees" -> pageNew=pageNew.concat("employees.fxml");
            case "btnPayments" -> pageNew=pageNew.concat("payments.fxml");
            case "btnProducts" -> pageNew=pageNew.concat("products.fxml");
            case "btnSales" -> pageNew=pageNew.concat("sales.fxml");
            case "btnSettings" -> pageNew=pageNew.concat("settings.fxml");
            case "btnLogout" -> pageNew=pageNew.concat("index.fxml");

            default -> pageNew = "index.fxml";
        }

        if(pageNew.isEmpty()) logger.error("PageNew is empty");
        logger.info(pageNew);
        GymSystemFX.changeScene(pageNew);

    }
}
