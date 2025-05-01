package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.service.BenefitService;
import com.bmastersystemgym.system_gym_web_service.service.MembershipService;
import com.bmastersystemgym.system_gym_web_service.service.UserService;
import com.bmastersystemgym.system_gym_web_service.utils.*;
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

    @FXML
    private ChoiceBox<BooleanOption> cBDiscounts;

    @FXML
    private TextField tFClasses;

    @FXML
    private ChoiceBox<BooleanOption> cBZoneVip;

    @FXML
    private TextField tFNotes;

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private BenefitService benefitService;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        cBDays.getItems().addAll("1", "30", "90", "180", "60");
        cBDays.setValue("30");

        cBDiscounts.getItems().addAll(
                new BooleanOption(false, "No"),
                new BooleanOption(true, "Sí")
        );
        cBDiscounts.setValue(new BooleanOption(false, "No"));

        cBZoneVip.getItems().addAll(
                new BooleanOption(false, "No"),
                new BooleanOption(true, "Sí")
        );
        cBZoneVip.setValue(new BooleanOption(false, "No"));

    }

    private boolean isValidMembership() {
        String name = tFName.getText().trim();
        String days = cBDays.getValue().trim();
        String price = tFPrice.getText().trim();
        Boolean discounts = cBDiscounts.getValue().getValue();
        String classes = tFClasses.getText().trim();
        Boolean zoneVip = cBZoneVip.getValue().getValue();
        String notes = tFNotes.getText().trim();

        if (!Validations.isValidName(name)) {
            MessagePopup.showMessage("El Nombre No Es Correcto","El nombre es inválido. Solo letras y no debe estar vacío.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return false;
        }

        if (!Validations.isValidDays(days)) {
            MessagePopup.showMessage("Los Dias No Son Correctos","Los dias no son validos debe ser numeros dentro de las opciones", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return false;
        }

        if (!Validations.isValidPrice(price)) {
            MessagePopup.showMessage("El Precio No Es Correcto","El precio no es correcto debe de ser un numero entre 1 y 100000", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return false;
        }

        if(!Validations.isValidBoolean(discounts)){
            MessagePopup.showMessage("Los Descuentos No Son Correctos","El aplica a descuentos no es correcto debe de ser Si o No", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return false;
        }

        if(!Validations.isValidClasses(classes)){
            MessagePopup.showMessage("El Numero De Clases No Es Correcto","El Numero de clases debe ser entero entre 1 y 1000", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return false;
        }

        if(!Validations.isValidBoolean(zoneVip)){
            MessagePopup.showMessage("La Zona Vip No Es Correcta","El Vip zona no es correcto debe de ser Si o No", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
            return false;
        }

        if(!Validations.isValidNote(notes)){
            MessagePopup.showMessage("La Nota No Es Correcta","La nota no es correcta debe de ser maximo 250 caracteres", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false );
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
        cBDiscounts.setValue(new BooleanOption(false, "No"));
        tFClasses.clear();
        cBZoneVip.setValue(new BooleanOption(false, "No"));
        tFNotes.clear();
    }

    private void setValues(Membership membership, Benefit benefit) {
        tFID.setText(String.valueOf(membership.getId()));
        tFDate.setText(String.valueOf(membership.getLastUpdateDate()));
        tFName.setText(membership.getName());
        cBDays.setValue(String.valueOf(membership.getDurationDays()));
        tFPrice.setText(String.valueOf(membership.getPrice()));

        cBDiscounts.setValue(BooleanOption.fromValue(cBDiscounts.getItems(), benefit.getAccessToDiscountedProducts()));
        tFClasses.setText(String.valueOf(benefit.getFreeClasses()));
        cBZoneVip.setValue(BooleanOption.fromValue(cBZoneVip.getItems(), benefit.getAccessToPremiumArea()));
        tFNotes.setText(benefit.getNotes());

    }

    private void saveOrUpdateMembership(Membership membership, Benefit benefit, boolean isNew) {
        boolean confirm = MessagePopup.showConfirm(
                "Confirmar",
                isNew ? "¿Estás seguro de ingresar la membresía?" : "¿Estás seguro de actualizar la membresía?",
                "Aceptar",
                Colors.GREEN_BOUTON,
                Colors.GREEN_TEXT,
                true
        );

        if (!confirm) {
            logger.info("Operación cancelada por el usuario.");
            resetValues();
            return;
        }

        try {
            Membership savedMembership = membershipService.saveMembershipWithBenefit(membership, benefit);

            tFID.setText(String.valueOf(savedMembership.getId()));
            tFDate.setText(String.valueOf(savedMembership.getLastUpdateDate()));

            MessagePopup.showMessage(
                    "Guardado con éxito",
                    "La membresía se guardó correctamente",
                    "Cerrar",
                    Colors.GREEN_BOUTON,
                    Colors.GREEN_TEXT,
                    false
            );

        } catch (Exception e) {
            logger.error("Error al guardar la membresía con beneficio: " + e.getMessage());
            MessagePopup.showMessage(
                    "Ha ocurrido un error",
                    "No se pudo guardar la membresía",
                    "Cerrar",
                    Colors.RED_BOUTON,
                    Colors.RED_TEXT,
                    false
            );
        }
    }

    private boolean showMembershipIfFound(Optional<Membership> membershipOptional, Optional<Benefit> benefitOptional) {
        if (membershipOptional.isPresent() && benefitOptional.isPresent()) {
            setValues(membershipOptional.get(), benefitOptional.get());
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
            if(membershipService.getMembershipById(id).isPresent()) {
                Membership membership = membershipService.getMembershipById(id).get();
                isFound = showMembershipIfFound(membershipService.getMembershipById(id), benefitService.findByMembershipId(membership));
            }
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
        Boolean discounts = cBDiscounts.getValue().getValue();
        Integer classes = Integer.valueOf(tFClasses.getText().trim());
        Boolean vipZone = cBZoneVip.getValue().getValue();
        String notes = tFNotes.getText().trim();

        Membership newMembership = new Membership(
                tFName.getText().trim(),
                price,
                days
        );

        Benefit benefit = new Benefit(newMembership, discounts, classes, vipZone,notes);

        saveOrUpdateMembership(newMembership, benefit, true);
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

        Optional<Benefit> existingBenefit = benefitService.findByMembershipId(membershipToUpdate);

        if (existingBenefit.isEmpty()) return;

        Benefit benefitToUpdate = existingBenefit.get();

        membershipToUpdate.setName(tFName.getText().trim());
        membershipToUpdate.setDurationDays(Integer.valueOf(cBDays.getValue().trim()));
        membershipToUpdate.setPrice(Double.parseDouble(tFPrice.getText().trim()));

        benefitToUpdate.setFreeClasses(Integer.valueOf(tFClasses.getText().trim()));
        benefitToUpdate.setAccessToDiscountedProducts(cBDiscounts.getValue().getValue());
        benefitToUpdate.setAccessToPremiumArea(cBZoneVip.getValue().getValue());
        benefitToUpdate.setNotes(tFNotes.getText().trim());

        saveOrUpdateMembership(membershipToUpdate, benefitToUpdate, false);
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
    public void setId(IdInfo membershipId) {
        tFSearch.setText(membershipId.getId().toString());
        handleSearch();
    }

}
