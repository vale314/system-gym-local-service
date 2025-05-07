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
    private Button btnNewSubscription;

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
        logger.info("Inicializando controlador...");

        // Siempre comienza con el botón deshabilitado
        btnViewAllMemberships.setDisable(true);

        // Recupera todo del contexto
        if (subscriptionContext.getSubscription() != null) {
            this.subscription = subscriptionContext.getSubscription();
            this.user = subscriptionContext.getUser();
            this.membership = subscriptionContext.getMembership();
            this.benefit = subscriptionContext.getBenefit();
            this.id_User = subscriptionContext.getUserId();
            this.id_Membership = subscriptionContext.getMembershipId();

            btnViewAllMemberships.setDisable(!this.subscription.getActive());
        } else {
            // Si no hay subscripción, el botón queda activado para nuevo registro
            btnViewAllMemberships.setDisable(false);
        }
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
        if(id.equals("btnViewAllSubscription")) {
            Routes.navigateToWithPrev(Routes.VIEW_ALL_SUBSCRIPTIONS, Routes.SUBSCRIPTION);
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
        // Limpia campos de texto
        tFID.clear();
        tFDate.clear();
        tFName.clear();
        tFPrice.clear();
        tFMembership.clear();
        tFDays.clear();
        tFClasses.clear();
        tFDiscounts.clear();
        tfNotes.clear();
        tFLeftDay.clear();

        // Limpia etiquetas y botones
        lbMembership.setText("");
        btnViewAllMemberships.setDisable(true);

        // Limpia IDs y objetos locales
        this.id_User = null;
        this.id_Membership = null;
        this.user = null;
        this.membership = null;
        this.benefit = null;
        this.subscription = null;

        // Limpia contexto global
        subscriptionContext.resetContext();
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
        if (user == null || membership == null || benefit == null) {
            logger.warn("No se puede establecer valores: user, membership o benefit son nulos");
            lbMembership.setText("Datos incompletos para mostrar la membresía");
            btnNewSubscription.setDisable(true);
            btnViewAllMemberships.setDisable(true);
            return;
        }

        // Datos del usuario y membresía
        tFName.setText(user.getName() != null ? user.getName() : "");
        tFMembership.setText(membership.getName() != null ? membership.getName() : "");
        tFDays.setText(String.valueOf(membership.getDurationDays()));
        tFPrice.setText(String.valueOf(membership.getPrice()));

        // Datos del beneficio
        tFDiscounts.setText(Boolean.TRUE.equals(benefit.getAccessToDiscountedProducts()) ? "SI" : "No");
        tFClasses.setText(String.valueOf(benefit.getFreeClasses()));
        tfNotes.setText(benefit.getNotes() != null ? benefit.getNotes() : "");

        // Días restantes
        long remainingDays = (subscription != null && subscription.getEndDate() != null)
                ? getRemainingDays(subscription.getEndDate())
                : 0;
        tFLeftDay.setText(String.valueOf(remainingDays));

        // Evaluar estado de la membresía
        if (subscription == null) {
            setMembershipState("Membresía NO ASOCIADA", "AGREGAR SUSCRIPCIÓN", "AGREGAR MEMBRESÍA", true, true);
        } else if (subscription.getStartDate() == null || subscription.getEndDate() == null) {
            // Asociada pero sin fechas → aún no pagada
            setMembershipState("Membresía ASOCIADA, NO PAGADA", "AGREGAR SUSCRIPCIÓN", "AGREGAR SUSCRIPCIÓN", false, false);
        } else if (Boolean.TRUE.equals(subscription.getActive())) {
            setMembershipState("Membresía ACTIVA", "SELECCIONAR MEMBRESÍA", "SELECCIONAR MEMBRESÍA", false, false);
        } else {
            setMembershipState("Membresía VENCIDA", "CAMBIAR SUSCRIPCIÓN", "CAMBIAR MEMBRESÍA", false, false);
        }
    }

    private void setMembershipState(String labelText, String newSubText, String viewAllText, boolean activeNewSubcription, boolean activeViewAllMembership) {
        lbMembership.setText(labelText);
        btnNewSubscription.setText(newSubText);
        btnViewAllMemberships.setText(viewAllText);
        btnNewSubscription.setDisable(!activeNewSubcription);
        btnViewAllMemberships.setDisable(!activeViewAllMembership);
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
                setValues();
            });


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

        if(user == null || membership == null || subscriptionContext == null) {
            MessagePopup.showMessage("Error No Se Pudo Guardar", "Paso Un Error No Pudo Guardar", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
            return;
        }

        Subscription subscription = new Subscription(this.user, this.membership, null, null);

        try {
            subscriptionService.saveSubscription(subscription);
        }catch (Exception e) {
            logger.error("Error al guardar el usuario", e.getMessage());
            e.printStackTrace();
        }
    }

    public void handleDelete() {
        boolean confirm = MessagePopup.showConfirm(
                "Confirmar",
                "¿Estás seguro de eliminar la subscripción?",
                "Aceptar",
                Colors.RED_BOUTON,
                Colors.RED_TEXT,
                true
        );

        if (!confirm) {
            return;
        }

        if (subscription == null) {
            MessagePopup.showMessage("Se Encontró Un Error", "No se encontró la subscripción", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            return;
        }

        try {
            logger.info("subcription: {}", subscription);
            subscriptionService.deleteSubscription(subscription.getId());
        } catch (Exception e) {
            logger.error("Error al eliminar subscripción: " + e.getMessage(), e);
            MessagePopup.showMessage("Error", "Ocurrió un error al intentar eliminar la subscripción", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
        }

        MessagePopup.showMessage("Subscripción Eliminada", "La subscripción se elimino con éxito", "Cerrar", Colors.GREEN_BOUTON, Colors.GREEN_TEXT, false);
        resetValues();
    }

    public void handleReset(){
        resetValues();
    }

}
