package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.service.UserService;
import com.bmastersystemgym.system_gym_web_service.utils.Colors;
import com.bmastersystemgym.system_gym_web_service.utils.MessagePopup;
import com.bmastersystemgym.system_gym_web_service.utils.Routes;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.scene.control.Button;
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
            MessagePopup.showMessage("Ah Ocurrido Un Error","El nombre es inválido. Solo letras y no debe estar vacío.", Colors.RED_BOUTON, Colors.RED_TEXT );
            return;
        }

        if (email.isEmpty() || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            MessagePopup.showMessage("Ah Ocurrido Un Error","El correo electrónico no es válido.", Colors.RED_BOUTON, Colors.RED_TEXT );
            return;
        }

        if (phone.isEmpty() || !phone.matches("^\\d{10}$")) {
            MessagePopup.showMessage("Ah Ocurrido Un Error","El número telefónico debe contener exactamente 10 dígitos.", Colors.RED_BOUTON, Colors.RED_TEXT );
            return;
        }

        User newUser = new User(name, email, phone);
        User userSave = null;

        try {
            userSave = userService.saveUser(newUser);
        } catch (Exception e) {
            MessagePopup.showMessage("Ah Ocurrido Un Error","No se pudo guardar el usuario", Colors.RED_BOUTON, Colors.RED_TEXT );
        }finally {
            if (userSave != null) {
                tFID.setText(Integer.toString(userSave.getId()));
                tFDate.setText(String.valueOf(userSave.getRegistrationDate()));
                MessagePopup.showMessage("Guardado Con Exito","El usuario se guardo correctamente\n\n Seras redirigido a membresias para asiganarlo correctamente", Colors.GREEN_BOUTON, Colors.GREEN_TEXT );
            }else
                MessagePopup.showMessage("Ah Ocurrido Un Error","No se pudo guardar el usuario (Null)", Colors.RED_BOUTON, Colors.RED_TEXT );
        }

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
