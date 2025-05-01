package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.service.UserService;
import com.bmastersystemgym.system_gym_web_service.utils.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;

import java.io.IOException;
import java.net.URL;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
public class UsersController implements Initializable, HasId {

    private static final Logger logger = LoggerFactory.getLogger(UsersController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private UserSearch userSearch;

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

    private void resetValues() {
        tFID.clear();
        tFDate.clear();
        tFName.clear();
        tFEmail.clear();
        tFNumber.clear();
        tFSearch.clear();
    }

    private void setValues(User user) {
        tFID.setText(String.valueOf(user.getId()));
        tFDate.setText(String.valueOf(user.getRegistrationDate()));
        tFName.setText(user.getName());
        tFEmail.setText(user.getEmail());
        tFNumber.setText(user.getPhone());
    }

    private boolean showUserIfFound(Optional<User> userOptional) {
        if (userOptional.isPresent()) {
            setValues(userOptional.get());
            return true;
        }
        return false;
    }

    private boolean isValidUser() {
        String name = tFName.getText().trim();
        String email = tFEmail.getText().trim();
        String phone = tFNumber.getText().trim();

        boolean valid = true;

        if (!Validations.isValidName(name)) {
            MessagePopup.showMessage("Ah Ocurrido Un Error","El nombre es inválido. Solo letras y no debe estar vacío.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            valid = false;
        }

        if (!email.isEmpty() && !Validations.isValidEmail(email)) {
            MessagePopup.showMessage("Ah Ocurrido Un Error","El correo electrónico no es válido.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            valid = false;
        }

        if (!Validations.isValidPhone(phone)) {
            MessagePopup.showMessage("Ah Ocurrido Un Error","El número telefónico debe contener exactamente 10 dígitos.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            valid = false;
        }

        return valid;
    }

    private void saveOrUpdateUser(User user, boolean isNew) throws IOException {
        boolean confirm = MessagePopup.showConfirm(
                "Confirmar",
                isNew ? "¿Estás seguro de ingresar el usuario?" : "¿Estás seguro de actualizar el usuario?",
                "Aceptar",
                Colors.GREEN_BOUTON,
                Colors.GREEN_TEXT,
                true
        );

        if (!confirm) {
            resetValues();
            return;
        }

        if(!user.getEmail().isEmpty()) {
            boolean emailInUse = isNew
                    ? userService.isEmailInUse(user.getEmail())
                    : userService.isEmailInUse(user.getEmail(), user.getId());


            if (emailInUse) {
                MessagePopup.showMessage(
                        "Usuario duplicado",
                        "Ya existe un usuario con ese email.",
                        "Cerrar",
                        Colors.RED_BOUTON,
                        Colors.RED_TEXT,
                        false
                );
                return;
            }
        }

        User savedUser = null;

        try {
            savedUser = userService.saveUser(user);
        } catch (Exception e) {
            MessagePopup.showMessage(
                    "Ha ocurrido un error",
                    "No se pudo guardar el usuario.",
                    "Cerrar",
                    Colors.RED_BOUTON,
                    Colors.RED_TEXT,
                    false
            );
        } finally {
            if (savedUser != null) {
                tFID.setText(String.valueOf(savedUser.getId()));
                tFDate.setText(String.valueOf(savedUser.getRegistrationDate()));
                MessagePopup.showMessage(
                        "Guardado con éxito",
                        isNew ?
                            "El usuario se guardó correctamente\n\n Serás redirigido a membresías para asignarlo correctamente.":
                            "El usario de guradó correctamente.",
                        "Cerrar",
                        Colors.GREEN_BOUTON,
                        Colors.GREEN_TEXT,
                        false
                );

                if(isNew) Routes.navigateTo("memberships");

            }
        }
    }

    public void handleSearch() {
        String input = tFSearch.getText();

        if (!Validations.isValidId(input)) {
            MessagePopup.showMessage("Campo inválido", "El campo debe ser numérico y no vacío.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
            return;
        }

        boolean isFound = false;

        if (input.length() < 4) {
            try {
                Integer id = Integer.parseInt(input);
                isFound = showUserIfFound(userSearch.searchById(id));
                if (isFound) return;
            } catch (NumberFormatException e) {
                logger.error("Error al parsear ID: {}", input, e);
            }
        }

        if (!Validations.isValidPhone(input)) {
            MessagePopup.showMessage("Número inválido", "El número debe tener 10 dígitos.","Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
            return;
        }

        isFound = showUserIfFound(userSearch.searchByPhone(input));
        if (isFound) return;

        MessagePopup.showMessage("Búsqueda finalizada", "No se encontró el usuario.","Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
        resetValues();
    }

    public void handleDelete(ActionEvent actionEvent) {
        String idString = tFID.getText().trim();

        if (!Validations.isValidId(idString)) {
            MessagePopup.showMessage(
                    "Usuario no encontrado",
                    "Primero realiza una búsqueda.",
                    "Cerrar",
                    Colors.RED_BOUTON,
                    Colors.RED_TEXT,
                    false
            );
            return;
        }

        Integer id = Integer.parseInt(idString);
        Optional<User> existingUser = userService.getUserById(id);

        if (existingUser.isEmpty()) {
            MessagePopup.showMessage(
                    "Usuario no encontrado",
                    "No se encontró ningún usuario con ese ID.",
                    "Cerrar",
                    Colors.RED_BOUTON,
                    Colors.RED_TEXT,
                    false
            );
            return;
        }

        boolean confirm = MessagePopup.showConfirm(
                "Confirmar eliminación",
                "¿Estás seguro de eliminar este usuario?\nEsta acción no se puede deshacer.",
                "Eliminar",
                Colors.RED_BOUTON,
                Colors.RED_TEXT,
                true
        );

        if (!confirm) {
            resetValues();
            return;
        }

        try {
            userService.deleteUser(id);
            MessagePopup.showMessage(
                    "Usuario eliminado",
                    "El usuario ha sido eliminado exitosamente.",
                    "Cerrar",
                    Colors.GREEN_BOUTON,
                    Colors.GREEN_TEXT,
                    false
            );
            resetValues();
        } catch (Exception e) {
            MessagePopup.showMessage(
                    "Error al eliminar",
                    "No se pudo eliminar el usuario.\nVerifica que no tenga datos relacionados (membresías, pagos, etc).",
                    "Cerrar",
                    Colors.RED_BOUTON,
                    Colors.RED_TEXT,
                    false
            );
        }
    }

    public void handleUpdate(ActionEvent actionEvent) throws IOException{
        String idString = tFID.getText().trim();

        if (!Validations.isValidId(idString)) {
            MessagePopup.showMessage("No fue encontrado el usuario","Primero realiza una búsqueda", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return;
        }

        if (!isValidUser()) return;

        Integer id = Integer.parseInt(idString);
        Optional<User> existingUser = userService.getUserById(id);

        if (existingUser.isEmpty()) return;

        User userToUpdate = existingUser.get();
        userToUpdate.setName(tFName.getText().trim());
        userToUpdate.setEmail(tFEmail.getText().trim());
        userToUpdate.setPhone(tFNumber.getText().trim());

        saveOrUpdateUser(userToUpdate, false);
    }

    public void handleNew(ActionEvent actionEvent) throws Exception {
        if (!isValidUser()) return;

        User newUser = new User(
                tFName.getText().trim(),
                tFEmail.getText().trim(),
                tFNumber.getText().trim()
        );

        saveOrUpdateUser(newUser, true);
    }

    public void handleReset(ActionEvent actionEvent){
        resetValues();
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

        if( id.equals("btnViewAllUsers")) {
            Routes.navigateToWithPrev(Routes.VIEW_ALL_USERS, Routes.USERS);
        }

        Routes.navigateTo(id);
    }

    @Override
    public void setId(IdInfo idInfo) {
        tFSearch.setText(idInfo.getId().toString());
        handleSearch();
    }
}
