package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.presentation.GymSystemFX;
import com.bmastersystemgym.system_gym_web_service.utils.Routes;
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

        String id = source.getId();

        Routes.navigateTo(id);

    }
}
