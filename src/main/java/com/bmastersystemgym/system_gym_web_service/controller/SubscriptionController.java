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
import javafx.scene.control.TextInputControl;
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
import java.util.stream.Stream;

@Component
public class SubscriptionController implements Initializable, HasId {
    private static final Logger logger = LoggerFactory.getLogger(SubscriptionController.class);

    // FXML fields: Usuario
    @FXML
    private TextField tFID, tFDate, tFName, tFMembership, tFDays, tFPrice, tFDiscounts, tFClasses, tFLeftDay, tfNotes;
    @FXML
    private Label lbMembership;
    @FXML
    private Button btnViewAllMemberships, btnNewSubscription;

    // Servicios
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

    // Estado actual
    private Integer id_User, id_Membership;
    private User user;
    private Membership membership;
    private Benefit benefit;
    private Subscription subscription;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        logger.info("Inicializando controlador de subscripciones...");
        btnViewAllMemberships.setDisable(true);

        if (subscriptionContext.getSubscription() != null) {
            loadFromContext();
        } else {
            btnViewAllMemberships.setDisable(false);
        }
    }

    private void loadFromContext() {
        this.subscription = subscriptionContext.getSubscription();
        this.user = subscriptionContext.getUser();
        this.membership = subscriptionContext.getMembership();
        this.benefit = subscriptionContext.getBenefit();
        this.id_User = subscriptionContext.getUserId();
        this.id_Membership = subscriptionContext.getMembershipId();

        btnViewAllMemberships.setDisable(!Boolean.TRUE.equals(subscription.getActive()));
    }

    @FXML
    private void handleRoutesImages(MouseEvent event) throws IOException {
        String id = ((Node) event.getSource()).getId();
        if ("imgBack".equals(id)) {
            Routes.navigateTo(id, Routes.DASHBOARD);
        } else {
            resetValues();
            Routes.navigateTo(id);
        }
    }

    public void handleRoutes(ActionEvent actionEvent) throws IOException {
        String id = ((Node) actionEvent.getSource()).getId();
        switch (id) {
            case "btnViewAllUsers" -> Routes.navigateToWithPrev(Routes.VIEW_ALL_USERS, Routes.SUBSCRIPTION);
            case "btnViewAllMemberships" -> Routes.navigateToWithPrev(Routes.VIEW_ALL_MEMBERSHIPS, Routes.SUBSCRIPTION);
            case "btnViewAllSubscription" ->
                    Routes.navigateToWithPrev(Routes.VIEW_ALL_SUBSCRIPTIONS, Routes.SUBSCRIPTION);
            default -> {
                resetValues();
                Routes.navigateTo(id);
            }
        }
    }

    @Override
    public void setId(IdInfo idInfo) {
        switch (idInfo.getRoute()) {
            case Routes.VIEW_ALL_USERS -> {
                this.id_User = idInfo.getId();
                subscriptionContext.setUserId(id_User);
                handleSearchUser();
            }
            case Routes.VIEW_ALL_MEMBERSHIPS -> {
                if (this.user != null) {
                    this.id_Membership = idInfo.getId();
                    subscriptionContext.setMembershipId(id_Membership);
                    getValues();
                }
            }
            case Routes.VIEW_ALL_SUBSCRIPTIONS -> getSubscriptionById(idInfo.getId());
        }
    }

    private void resetValues() {
        Stream.of(tFID, tFDate, tFName, tFPrice, tFMembership, tFDays, tFClasses, tFDiscounts, tfNotes, tFLeftDay)
                .forEach(TextInputControl::clear);
        lbMembership.setText("");
        btnViewAllMemberships.setDisable(true);
        id_User = id_Membership = null;
        user = null;
        membership = null;
        benefit = null;
        subscription = null;
        subscriptionContext.resetContext();
    }

    private void getSubscriptionById(Integer id) {
        subscriptionService.getSubscriptionById(id).ifPresentOrElse(sub -> {
            this.subscription = sub;
            this.user = userService.getUserById(sub.getUser().getId()).orElse(null);
            this.membership = membershipService.getMembershipById(sub.getMembership().getId()).orElse(null);
            this.benefit = benefitService.findByMembershipId(this.membership).orElse(null);

            if (user == null || membership == null || benefit == null) return;

            subscriptionContext.setSubscription(subscription);
            subscriptionContext.setUser(user);
            subscriptionContext.setMembership(membership);
            subscriptionContext.setBenefit(benefit);
            subscriptionContext.setUserId(user.getId());
            subscriptionContext.setBenefitId(benefit.getId());

            setValues();
        }, () -> MessagePopup.showMessage("Usuario No Encontrado", "No pudo encontrarse el usuario.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false));
    }

    private Optional<Subscription> getSubscription(Integer idUser) {
        return subscriptionService.findByUserId(idUser);
    }

    private long getRemainingDays(LocalDate endDate) {
        LocalDate today = LocalDate.now();
        return !endDate.isAfter(today) ? 0 : ChronoUnit.DAYS.between(today, endDate);
    }

    private void setValues() {
        if (user == null || membership == null || benefit == null) {
            logger.warn("Valores incompletos para mostrar subscripción");
            lbMembership.setText("Datos incompletos para mostrar la membresía");
            btnNewSubscription.setDisable(true);
            btnViewAllMemberships.setDisable(true);
            return;
        }

        tFName.setText(defaultIfNull(user.getName()));
        tFMembership.setText(defaultIfNull(membership.getName()));
        tFDays.setText(String.valueOf(membership.getDurationDays()));
        tFPrice.setText(String.valueOf(membership.getPrice()));
        tFDiscounts.setText(Boolean.TRUE.equals(benefit.getAccessToDiscountedProducts()) ? "SI" : "NO");
        tFClasses.setText(String.valueOf(benefit.getFreeClasses()));
        tfNotes.setText(defaultIfNull(benefit.getNotes()));
        tFLeftDay.setText(String.valueOf(subscription != null && subscription.getEndDate() != null
                ? getRemainingDays(subscription.getEndDate())
                : 0));

        // Estado de la suscripción
        if (subscription == null) {
            setMembershipState("Membresía NO ASOCIADA", "AGREGAR SUSCRIPCIÓN", "AGREGAR MEMBRESÍA", true, true);
        } else if (subscription.getStartDate() == null || subscription.getEndDate() == null) {
            setMembershipState("Membresía ASOCIADA, NO PAGADA", "AGREGAR SUSCRIPCIÓN", "AGREGAR SUSCRIPCIÓN", false, false);
        } else if (Boolean.TRUE.equals(subscription.getActive())) {
            setMembershipState("Membresía ACTIVA", "SELECCIONAR MEMBRESÍA", "SELECCIONAR MEMBRESÍA", false, false);
        } else {
            setMembershipState("Membresía VENCIDA", "CAMBIAR SUSCRIPCIÓN", "CAMBIAR MEMBRESÍA", false, false);
        }
    }

    private void setMembershipState(String labelText, String newSubText, String viewAllText, boolean enableNew, boolean enableView) {
        lbMembership.setText(labelText);
        btnNewSubscription.setText(newSubText);
        btnViewAllMemberships.setText(viewAllText);
        btnNewSubscription.setDisable(!enableNew);
        btnViewAllMemberships.setDisable(!enableView);
    }

    private void getValues() {
        membershipService.getMembershipById(this.id_Membership).ifPresent(mem -> {
            this.membership = mem;
            benefitService.findByMembershipId(mem).ifPresent(ben -> {
                this.benefit = ben;
                setValues();
            });
        });
    }

    private void handleSearchUser() {
        if (!Validations.isValidId(id_User)) {
            MessagePopup.showMessage("Campo inválido", "El campo debe ser numérico y no vacío.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
            return;
        }

        userSearch.searchById(id_User).ifPresentOrElse(foundUser -> {
            this.user = foundUser;
            subscriptionContext.setUser(user);
            tFName.setText(user.getName());

            getSubscription(id_User).ifPresent(sub -> {
                this.subscription = sub;
                subscriptionContext.setSubscription(subscription);
                this.id_Membership = sub.getMembership().getId();
                getValues();
                setValues();
            });

        }, () -> {
            MessagePopup.showMessage("Usuario No Encontrado", "No se encontró el usuario", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
        });
    }

    public void handleNew() {
        boolean confirm = MessagePopup.showConfirm("Confirmar", "¿Estás seguro de ingresar el usuario?", "Aceptar", Colors.GREEN_BOUTON, Colors.GREEN_TEXT, true);
        if (!confirm) {
            resetValues();
            return;
        }

        if (user == null || membership == null || subscriptionContext == null) {
            MessagePopup.showMessage("Error No Se Pudo Guardar", "Paso Un Error No Pudo Guardar", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
            return;
        }

        try {
            subscriptionService.saveSubscription(new Subscription(this.user, this.membership, null, null));
            MessagePopup.showMessage("Subscripción Agregada", "Se guardó correctamente la subscripción", "Cerrar", Colors.GREEN_BOUTON, Colors.GREEN_TEXT, false);
            resetValues();
        } catch (Exception e) {
            logger.error("Error al guardar el usuario", e);
            MessagePopup.showMessage("Error", "No se pudo guardar la subscripción", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
        }
    }

    public void handleDelete() {
        boolean confirm = MessagePopup.showConfirm("Confirmar", "¿Estás seguro de eliminar la subscripción?", "Aceptar", Colors.RED_BOUTON, Colors.RED_TEXT, true);
        if (!confirm || subscription == null) {
            MessagePopup.showMessage("Error", "No se encontró la subscripción", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            return;
        }

        try {
            subscriptionService.deleteSubscription(subscription.getId());
            MessagePopup.showMessage("Subscripción Eliminada", "La subscripción se eliminó con éxito", "Cerrar", Colors.GREEN_BOUTON, Colors.GREEN_TEXT, false);
            resetValues();
        } catch (Exception e) {
            logger.error("Error al eliminar subscripción: ", e);
            MessagePopup.showMessage("Error", "Error al eliminar la subscripción", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
        }
    }

    public void handleReset() {
        resetValues();
    }

    private String defaultIfNull(String value) {
        return value != null ? value : "";
    }
}