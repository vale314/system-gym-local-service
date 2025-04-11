package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.presentation.GymSystemFX;
import com.bmastersystemgym.system_gym_web_service.service.UserService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javafx.scene.control.*;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

@Component
public class IndexController implements Initializable {
    private static final Logger logger = LoggerFactory.getLogger(IndexController.class);

    @Autowired
    private UserService userService;

    @FXML
    private Button btnLogin;

    @FXML
    private Label txtMessage;

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;


    public void userLogin(ActionEvent event) throws IOException {
        checkLogin();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    private void checkLogin() throws IOException {
        String username = txtUsername.getText();
        String password = txtPassword.getText();

        if(username.isEmpty() || password.isEmpty()){
            txtMessage.setText("Los campos no pueden estar vacios");
            return;
        }

        if (username.equals("admin") && password.equals("admin")){
            txtMessage.setText("Bienvenido al administrador");
            GymSystemFX.changeScene("/templates/dashboard.fxml");
            return;
        }

        txtMessage.setText("Credenciales Incorrectas");

    }
}
