package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.context.SubscriptionContext;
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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
public class SubscriptionController implements Initializable, HasId {

    private static final Logger logger = LoggerFactory.getLogger(SubscriptionController.class);

    @FXML
    private TextField tFID;

    @FXML
    private TextField tFDate;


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

    @FXML
    private Label lbMembership;

    @FXML
    private Button btnViewAllMemberships;

    @FXML
    private TextField tfNotes;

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

    @Autowired
    private SubscriptionContext subscriptionContext;

    private Integer id_User;

    private Integer id_Membership;

    private User user;

    private Membership membership;

    private Benefit benefit;

    private Subscription subscription;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        btnViewAllMemberships.setDisable(true);

        Membership membership = subscriptionContext.getMembership();
        User user = subscriptionContext.getUser();
        Benefit benefit = subscriptionContext.getBenefit();
        Integer id_User = subscriptionContext.getUserId();
        Integer id_Membership = subscriptionContext.getMembershipId();


        if(membership != null) this.membership = membership;
        if(user != null) this.user = user;
        if(benefit != null) this.benefit = benefit;
        if(subscriptionContext.getSubscription() != null) this.subscription = subscriptionContext.getSubscription();

        if (id_User != null) this.id_User = id_User;
        if (id_Membership != null) this.id_Membership = id_Membership;

        if(this.subscription != null)
            btnViewAllMemberships.setDisable(!this.subscription.getActive());

        if(this.subscription == null) btnViewAllMemberships.setDisable(false);

    }

    @FXML
    private void handleRoutesImages(MouseEvent event) throws IOException {
        Node clickedNode = (Node) event.getSource();
        String id = clickedNode.getId();

        if( id.equals("imgBack")) {
            Routes.navigateTo(id, Routes.DASHBOARD);
            return;
        }

        resetValues();
        Routes.navigateTo(id);
    }

    public void handleRoutes(ActionEvent actionEvent) throws IOException{
        Node source = (Node) actionEvent.getSource();
        String id = source.getId();

        if( id.equals("btnViewAllUsers")) {
            Routes.navigateToWithPrev(Routes.VIEW_ALL_USERS, Routes.SUBSCRIPTION);
            return;
        }
        if (id.equals("btnViewAllMemberships")) {
            Routes.navigateToWithPrev(Routes.VIEW_ALL_MEMBERSHIPS, Routes.SUBSCRIPTION);
            return;
        }

        resetValues();
        Routes.navigateTo(id);
    }

    @Override
    public void setId(IdInfo idInfo) {
        if(idInfo.getRoute().equals(Routes.VIEW_ALL_USERS)) {
            this.id_User = idInfo.getId();
            subscriptionContext.setUserId(id_User);
            handleSearchUser();
        }if(this.user != null && idInfo.getRoute().equals(Routes.VIEW_ALL_MEMBERSHIPS)) {
            this.id_Membership = idInfo.getId();
            subscriptionContext.setMembershipId(id_Membership);
            getValues();
        }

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
        tfNotes.clear();
        tFLeftDay.clear();
        lbMembership.setText("");
        btnViewAllMemberships.setDisable(true);

        this.id_User = null;
        this.id_Membership = null;

        this.user = null;
        this.membership = null;
        this.benefit = null;

        this.subscriptionContext.resetContext();
    }

    private Optional<Subscription> getSubscription(Integer idUser) {
        return subscriptionService.findByUserId(idUser);
    }

    public long getRemainingDays(LocalDate endDate) {

        LocalDate today = LocalDate.now();

        if (endDate.isBefore(today) || endDate.isEqual(today)) {
            return 0;
        }

        return ChronoUnit.DAYS.between(today, endDate);
    }


    private void setValues() {

        tFName.setText(user.getName());
        tFMembership.setText(membership.getName());
        tFDays.setText(String.valueOf(membership.getDurationDays()));
        tFPrice.setText(String.valueOf(membership.getPrice()));
        tFDiscounts.setText(benefit.getAccessToDiscountedProducts() ? "SI" : "No");
        tFClasses.setText(String.valueOf(benefit.getFreeClasses()));
        if (subscription != null && subscription.getEndDate() != null) {
            tFLeftDay.setText(String.valueOf(getRemainingDays(subscription.getEndDate())));
        } else {
            tFLeftDay.setText("0");
        }
        tfNotes.setText(benefit.getNotes());

        if(subscription != null)
            if(subscription.getActive())
                lbMembership.setText("Membresia Activa");
            else
                lbMembership.setText("Membresia Vencida");
        else
            lbMembership.setText("Membresia No Asignada");
    }

    private void getValues() {

        Optional<Membership> membershipOptional = membershipService.getMembershipById(this.id_Membership);

        if(membershipOptional.isEmpty()) return;

        Optional<Benefit> benefitOptional = benefitService.findByMembershipId(membershipOptional.get());

        if(benefitOptional.isEmpty()) return;

        this.benefit = benefitOptional.get();
        this.membership = membershipOptional.get();

        setValues();
    }


    private boolean isActiveSubscription(Subscription subscription) {
        return subscription.getEndDate().isAfter(LocalDate.now()) ||
                subscription.getEndDate().isEqual(LocalDate.now());
    }

    private void handleSearchUser() {

        if (!Validations.isValidId(id_User)) {
            MessagePopup.showMessage("Campo inválido", "El campo debe ser numérico y no vacío.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
            return;
        }

        try {
            boolean isFoundUser = showUserIfFound(userSearch.searchById(id_User));

            if(!isFoundUser) {
                MessagePopup.showMessage("Usuario No Encontrado", "El Usuario No Fue Encontrado", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
                return;
            };

            Optional<Subscription> isFoundSubscription = getSubscription(id_User);

            isFoundSubscription.ifPresent(value -> {
                this.subscription = value;
                subscriptionContext.setSubscription(subscription);

                this.id_Membership = this.subscription.getMembership().getId();
                getValues();
            });

            if (isFoundSubscription.isPresent() && isActiveSubscription(isFoundSubscription.get())) {
                lbMembership.setText("Membresia ACTIVA");
                btnViewAllMemberships.setDisable(true);
                return;

            }if(isFoundSubscription.isPresent()){
                lbMembership.setText("Membresia INACTIVA");
                btnViewAllMemberships.setDisable(true);
                getValues();
            } else {
                lbMembership.setText("Membresia NO ASOCIADA");
                btnViewAllMemberships.setDisable(false);
            }
            return;

        } catch (NumberFormatException e) {
            logger.error("Error al parsear ID: {}", id_User, e);
        }


        MessagePopup.showMessage("Búsqueda finalizada", "No se encontró el usuario.","Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
        resetValues();
    }

    private boolean showUserIfFound(Optional<User> userOptional) {
        if (userOptional.isPresent()) {
            this.user = userOptional.get();
            this.subscriptionContext.setUser(user);

            tFName.setText(user.getName());
            return true;
        }
        return false;
    }

    public void handleNew(){

        boolean confirm = MessagePopup.showConfirm(
                "Confirmar",
                 "¿Estás seguro de ingresar el usuario?",
                "Aceptar",
                Colors.GREEN_BOUTON,
                Colors.GREEN_TEXT,
                true
        );

        if (!confirm) {
            resetValues();
            return;
        }

        LocalDate endDate = LocalDate.now().plusDays(this.membership.getDurationDays());


        Optional<User> user = userService.getUserById(this.user.getId());
        Optional<Membership> membership = membershipService.getMembershipById(this.membership.getId());

        if(user.isEmpty() || membership.isEmpty()) {
            MessagePopup.showMessage("Error No Se Pudo Guardar", "Paso Un Error No Pudo Guardarse", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
            return;
        }

        logger.info(user.get().toString());
        logger.info(membership.get().toString());

        Subscription subscription = new Subscription(user.get(), membership.get(), LocalDate.now(), endDate);

        try {
            subscriptionService.saveSubscription(subscription);
        }catch (Exception e) {
            logger.error("Error al guardar el usuario", e.getMessage());
            e.printStackTrace();
        }
    }

    public void handleDelete(){

        if(subscription == null) {
            MessagePopup.showMessage("Se Encontro Un Error", "No se encontró la subscipccion","Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            return;
        }

        try {
            subscriptionService.deleteSubscription(subscription.getId());
        } catch (Exception e) {
            logger.error("Error al eliminar: " + e.getMessage(), e);
        }

        MessagePopup.showMessage("La subscripcion se elimino con exito", "Membresia eliminada con exito","Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
    }


    public void handleReset(){
        resetValues();
    }

}
