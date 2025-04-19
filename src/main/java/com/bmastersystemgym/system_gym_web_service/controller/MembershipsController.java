package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.service.MembershipService;
import com.bmastersystemgym.system_gym_web_service.utils.Colors;
import com.bmastersystemgym.system_gym_web_service.utils.MessagePopup;
import com.bmastersystemgym.system_gym_web_service.utils.Routes;
import com.bmastersystemgym.system_gym_web_service.utils.Validations;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
public class MembershipsController implements Initializable, HasId {

    private static final Logger logger = LoggerFactory.getLogger(UsersController.class);

    @FXML
    private TextField tFID;

    @FXML
    private TextField tFDate;

    @FXML
    private TextField tFSearch;

    @FXML
    private TextField tFName;

    @FXML
    private ChoiceBox<String> cBDays;

    @FXML
    private TextField tFPrice;

    @Autowired
    private MembershipService membershipService;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        cBDays.getItems().addAll("1", "30", "90", "180", "60");
        cBDays.setValue("30");
    }

    private boolean isValidMembership() {
        String name = tFName.getText().trim();
        String days = cBDays.getValue().trim();
        String price = tFPrice.getText().trim();

        if (!Validations.isValidName(name)) {
            MessagePopup.showMessage("El Dato No Es Correcto","El nombre es inválido. Solo letras y no debe estar vacío.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return false;
        }

        if (!Validations.isValidDays(days)) {
            MessagePopup.showMessage("El Dato No Es Correcto","Los dias no son validos debe ser numeros dentro de las opciones", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return false;
        }

        if (!Validations.isValidPrice(price)) {
            MessagePopup.showMessage("El Dato No Es Correcto","El precio no es correcto debe de ser un numero entre 1 y 100000", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return false;
        }

        return true;
    }

    private void resetValues() {
        tFID.clear();
        tFDate.clear();
        tFName.clear();
        cBDays.setValue("30");
        tFPrice.clear();
        tFSearch.clear();
    }

    private void setValues(Membership membership) {
        tFID.setText(String.valueOf(membership.getId()));
        tFDate.setText(String.valueOf(membership.getLastUpdateDate()));
        tFName.setText(membership.getName());
        cBDays.setValue(String.valueOf(membership.getDurationDays()));
        tFPrice.setText(String.valueOf(membership.getPrice()));
    }

    private void saveOrUpdateMembership(Membership membership, boolean isNew) {
        boolean confirm = MessagePopup.showConfirm(
                "Confirmar",
                isNew ? "¿Estás seguro de ingresar la membresia?" : "¿Estás seguro de actualizar la membresia?",
                "Aceptar",
                Colors.GREEN_BOUTON,
                Colors.GREEN_TEXT,
                true
        );

        logger.error(String.valueOf(!confirm));
        if (!confirm) {
            logger.error("Cancelado");
            resetValues();
            return;
        }

        Membership savedMembership = null;

        try {
            savedMembership = membershipService.saveMembership(membership);
        } catch (Exception e) {
            logger.error(e.getMessage());
            MessagePopup.showMessage(
                    "Ha ocurrido un error",
                    "No se pudo guardar la membresia",
                    "Cerrar",
                    Colors.RED_BOUTON,
                    Colors.RED_TEXT,
                    false
            );
        } finally {
            if (savedMembership != null) {
                tFID.setText(String.valueOf(savedMembership.getId()));
                tFDate.setText(String.valueOf(savedMembership.getLastUpdateDate()));
                MessagePopup.showMessage(
                        "Guardado con éxito",
                        "La membresia se guardó correctamente",
                        "Cerrar",
                        Colors.GREEN_BOUTON,
                        Colors.GREEN_TEXT,
                        false
                );
            }
        }
    }

    private boolean showMembershipIfFound(Optional<Membership> membershipOptional) {
        if (membershipOptional.isPresent()) {
            setValues(membershipOptional.get());
            return true;
        }
        return false;
    }

    public void handleSearch() {

        String input = tFSearch.getText();

        if (!Validations.isValidId(input)) {
            MessagePopup.showMessage("Campo inválido", "El campo debe ser numérico y no vacío.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
            return;
        }

        boolean isFound = false;

        try {
            Integer id = Integer.parseInt(input);
            isFound = showMembershipIfFound(membershipService.getMembershipById(id));
            logger.error(String.valueOf(isFound));
            if (isFound) return;
        } catch (NumberFormatException e) {
            logger.error("Error al parsear ID: {}", input, e);
        }


        MessagePopup.showMessage("Búsqueda finalizada", "No se encontró la membresia.","Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);

        resetValues();

    }

    public void handleNew(ActionEvent actionEvent) throws IOException {

        if (!isValidMembership()) return;

        double price = Double.parseDouble(tFPrice.getText().trim());
        Integer days = Integer.parseInt(cBDays.getValue().trim());

        Membership newMembership = new Membership(
                tFName.getText().trim(),
                price,
                days

        );

        saveOrUpdateMembership(newMembership, true);
        Routes.navigateTo("memberships");

    }

    public void handleDelete(ActionEvent actionEvent) {

        String idString = tFID.getText().trim();

        if (!Validations.isValidId(idString)) {
            MessagePopup.showMessage(
                    "Membresia no encontrado",
                    "Primero realiza una búsqueda.",
                    "Cerrar",
                    Colors.RED_BOUTON,
                    Colors.RED_TEXT,
                    false
            );
            return;
        }

        Integer id = Integer.parseInt(idString);
        Optional<Membership> existingMembership = membershipService.getMembershipById(id);

        if (existingMembership.isEmpty()) {
            MessagePopup.showMessage(
                    "Membresia no encontrada",
                    "No se encontró ninguna membresia con ese ID.",
                    "Cerrar",
                    Colors.RED_BOUTON,
                    Colors.RED_TEXT,
                    false
            );
            return;
        }

        boolean confirm = MessagePopup.showConfirm(
                "Confirmar eliminación",
                "¿Estás seguro de eliminar esta membresia?\nEsta acción no se puede deshacer.",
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
            Membership membership = existingMembership.get();
            membership.setActive(false);
            membershipService.saveMembership(membership);
            MessagePopup.showMessage(
                    "Membresia eliminada",
                    "La membresia se ha sido eliminado exitosamente.",
                    "Cerrar",
                    Colors.GREEN_BOUTON,
                    Colors.GREEN_TEXT,
                    false
            );
            resetValues();
        } catch (Exception e) {
            MessagePopup.showMessage(
                    "Error al eliminar",
                    "No se pudo eliminar la mambresia.\n",
                    "Cerrar",
                    Colors.RED_BOUTON,
                    Colors.RED_TEXT,
                    false
            );
        }

    }

    public void handleUpdate(ActionEvent actionEvent) {

        String idString = tFID.getText().trim();

        if (!Validations.isValidId(idString)) {
            MessagePopup.showMessage("No fue encontrada la membresia","Primero realiza una búsqueda", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return;
        }

        if (!isValidMembership()) return;

        Integer id = Integer.parseInt(idString);
        Optional<Membership> existingMembership = membershipService.getMembershipById(id);

        if (existingMembership.isEmpty()) return;

        Membership membershipToUpdate = existingMembership.get();

        membershipToUpdate.setName(tFName.getText().trim());
        membershipToUpdate.setDurationDays(Integer.valueOf(cBDays.getValue().trim()));
        membershipToUpdate.setPrice(Double.parseDouble(tFPrice.getText().trim()));

        saveOrUpdateMembership(membershipToUpdate, false);
    }

    public void handleReset(ActionEvent actionEvent) {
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

        Routes.navigateTo(id);
    }

    @Override
    public void setId(Integer membershipId) {
        tFSearch.setText(membershipId.toString());
        handleSearch();
    }

}
