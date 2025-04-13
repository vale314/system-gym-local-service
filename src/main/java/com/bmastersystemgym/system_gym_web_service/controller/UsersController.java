package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.service.UserService;
import com.bmastersystemgym.system_gym_web_service.utils.Routes;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UsersController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(UsersController.class);

    @Autowired
    private UserService userService;

    @FXML
    private Button btnViewAllUsers;

    @FXML
    private Label labelENumber;

    @FXML
    private Label labelEEmail;

    @FXML
    private Label labelEName;

    @FXML
    private Label labelWarning;

    @FXML
    private TextField tFNumber;

    @FXML
    private TextField tFEmail;

    @FXML
    private TextField tFName;

    @FXML
    private TextField tFID;

    @FXML
    private TextField tFDate;

    @FXML
    private TextField tFSearch;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }

    public void handleSearch (ActionEvent actionEvent) {

    }

    public void handleNew(ActionEvent actionEvent) {

        String name = tFName.getText().trim();
        String email = tFEmail.getText().trim();
        String phone = tFNumber.getText().trim();


        if (name.isEmpty() || !name.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$")) {
            logger.error("❌ Error: El nombre es inválido. Solo letras y no debe estar vacío.");
            return;
        }

        if (email.isEmpty() || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            logger.error("❌ Error: El correo electrónico no es válido.");
            return;
        }

        if (phone.isEmpty() || !phone.matches("^\\d{10}$")) {
            logger.error("❌ Error: El número telefónico debe contener exactamente 10 dígitos.");
            return;
        }

        User newUser = new User(name, email, phone);

        userService.saveUser(newUser);

    }

    public void handleDelete(ActionEvent actionEvent) {

    }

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

}
