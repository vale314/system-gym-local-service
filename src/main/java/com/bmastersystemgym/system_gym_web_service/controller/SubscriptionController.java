package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.Subscription;
import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.service.BenefitService;
import com.bmastersystemgym.system_gym_web_service.service.MembershipService;
import com.bmastersystemgym.system_gym_web_service.service.SubscriptionService;
import com.bmastersystemgym.system_gym_web_service.service.UserService;
import com.bmastersystemgym.system_gym_web_service.utils.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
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
public class SubscriptionController implements Initializable, HasId {

    private static final Logger logger = LoggerFactory.getLogger(SubscriptionController.class);

    @FXML
    private TextField tFID;

    @FXML
    private TextField tFDate;

    private Integer id_User;

    @FXML
    private TextField tFName;

    @FXML
    private TextField tFMembership;

    @FXML
    private TextField tFDays;

    @FXML
    private TextField tFPrice;

    @FXML
    private TextField tFDiscounts;

    @FXML
    private TextField tFClasses;

    @FXML
    private TextField tFLeftDay;

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private BenefitService benefitService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserSearch userSearch;

    @Autowired
    private SubscriptionService subscriptionService;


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

        if( id.equals("btnViewAllUsers")) {
            Routes.navigateToWithPrev(Routes.VIEW_ALL_USERS, Routes.SUBSCRIPTION);
        }

        Routes.navigateTo(id);
    }

    @Override
    public void setId(Integer SubscriptionId) {
        id_User = SubscriptionId;
        handleSearchUser();
    }

    private void resetValues() {
        tFID.clear();
        tFDate.clear();
        tFName.clear();
        id_User = null;
        tFPrice.clear();
        tFMembership.clear();
        tFDays.clear();
        tFClasses.clear();
        tFDiscounts.clear();
        tFLeftDay.clear();
    }

    public Optional<Subscription> getSubscription(Integer idUser) {
        return subscriptionService.findByUserId(idUser);
    }

    public void handleSearchUser() {

        if (!Validations.isValidId(id_User)) {
            MessagePopup.showMessage("Campo inválido", "El campo debe ser numérico y no vacío.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
            return;
        }

        try {
            boolean isFound = showUserIfFound(userSearch.searchById(id_User));
            logger.info(getSubscription(id_User).toString());
            if (isFound) return;
        } catch (NumberFormatException e) {
            logger.error("Error al parsear ID: {}", id_User, e);
        }


        MessagePopup.showMessage("Búsqueda finalizada", "No se encontró el usuario.","Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
        resetValues();
    }

    private boolean showUserIfFound(Optional<User> userOptional) {
        if (userOptional.isPresent()) {
            setValues(userOptional.get());
            return true;
        }
        return false;
    }

    private boolean showMembershipIfFound(Optional<Membership> membershipOptional, Optional<Benefit> benefitOptional) {
        if (membershipOptional.isPresent() && benefitOptional.isPresent()) {
            setValues(membershipOptional.get(), benefitOptional.get());
            return true;
        }
        return false;
    }

    private void setValues(Membership membership, Benefit benefit) {
        tFID.setText(String.valueOf(membership.getId()));
        tFDate.setText(String.valueOf(membership.getLastUpdateDate()));
        tFName.setText(membership.getName());
    }

    private void setValues(User user) {
        tFName.setText(user.getName());

    }

    public void handleNew(){}

    public void handleDelete(){}

    public void handleUpdate(){}

    public void handleReset(){}
}
