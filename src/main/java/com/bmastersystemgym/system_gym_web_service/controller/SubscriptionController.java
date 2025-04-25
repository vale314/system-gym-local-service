package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.utils.Routes;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

@Component
public class SubscriptionController implements Initializable, HasId {

    private static final Logger logger = LoggerFactory.getLogger(SubscriptionController.class);

    @FXML
    private TextField tFID;

    @FXML
    private TextField tFDate;

    @FXML
    private TextField tFSearch;

    @FXML
    private TextField tFName;

    @Override
    public void initialize(URL location, ResourceBundle resources) {}

    @FXML
    private void handleRoutesImages(MouseEvent event) throws IOException {
        Node clickedNode = (Node) event.getSource();
        String id = clickedNode.getId();

        if( id.equals("imgBack")) {
            Routes.navigateTo(id, Routes.DASHBOARD);
            return;
        }

        Routes.navigateTo(id);
    }

    public void handleRoutes(ActionEvent actionEvent) throws IOException{
        Node source = (Node) actionEvent.getSource();
        String id = source.getId();

        Routes.navigateTo(id);
    }

    @Override
    public void setId(Integer SubcriptionId) {
        tFSearch.setText(SubcriptionId.toString());
        handleSearch();
    }

    public void handleSearch() {
    }

    public void handleNew(){}

    public void handleDelete(){}

    public void handleUpdate(){}

    public void handleReset(){}
}
