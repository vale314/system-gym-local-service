package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.helpers.SubscriptionLoader;
import com.bmastersystemgym.system_gym_web_service.modelo.*;
import com.bmastersystemgym.system_gym_web_service.service.BenefitService;
import com.bmastersystemgym.system_gym_web_service.service.MembershipService;
import com.bmastersystemgym.system_gym_web_service.service.PaymentService;
import com.bmastersystemgym.system_gym_web_service.service.SubscriptionService;
import com.bmastersystemgym.system_gym_web_service.utils.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.ResourceBundle;

@Component
public class PaymentsControllers implements Initializable, HasId {


    @FXML
    private TextField tFName;

    @FXML
    private TextField tFID;

    @FXML
    private TextField tFDate;

    @FXML
    private TextField tFMembership;

    @FXML
    private TextField tFLastPaymentDate;

    @FXML
    private TextField tFLastPaymentMethod;

    @FXML
    private TextField tFDateExpired;

    @FXML
    private TextField tFDaysLeft;

    @FXML
    private TextField tFDays;

    @FXML
    private Label lbPayment;

    @FXML
    private Button btnNew;

    @FXML
    private Button btnRevokeLastPayment;

    @FXML
    private ChoiceBox<String> cBTypePayment;

    private User user;
    private Integer id_User;
    private Integer id_Membership;
    private Subscription subscription;
    private Membership membership;
    private Benefit benefit;
    private Payment payment;

    @Autowired
    private UserSearch userSearch;

    private static final Logger logger = LoggerFactory.getLogger(SubscriptionController.class);

    @Autowired
    private MembershipService membershipService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private BenefitService benefitService;

    @Autowired
    private SubscriptionLoader subscriptionLoader;

    @Autowired
    private PaymentService paymentService;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        user = null;
        id_User = null;
        subscription = null;
        id_Membership = null;
        membership = null;
        benefit = null;
        payment = null;

        cBTypePayment.getItems().addAll("Efectivo", "Tarjeta", "Transferencia", "No Especificado");
        cBTypePayment.setValue("Efectivo");

    }

    @FXML
    private void handleRoutesImages(MouseEvent event) throws IOException {
        Node clickedNode = (Node) event.getSource();
        String id = clickedNode.getId();

        if (id.equals("imgBack")) {
            Routes.navigateTo(id, Routes.DASHBOARD);
            return;
        }

        Routes.navigateTo(id);
    }

    private void resetValues() {
        tFName.clear();
        tFID.clear();
        tFDate.clear();
        tFMembership.clear();
        btnRevokeLastPayment.setVisible(false);
        tFLastPaymentDate.clear();
        tFLastPaymentMethod.clear();
        tFDateExpired.clear();
        tFDaysLeft.clear();
        tFDays.clear();

        lbPayment.setText("");  // Limpia la etiqueta de estado (si la usas como mensaje)

        // Reiniciar tipo de pago a valor por defecto
        if (cBTypePayment.getItems().contains("Efectivo")) {
            cBTypePayment.setValue("Efectivo");
        } else {
            cBTypePayment.setValue(null);
        }

        // Opcional: cambiar texto del botón de nuevo pago
        btnNew.setText("Pagar Membresía");
        btnNew.setDisable(false);

        // También puedes resetear variables internas si quieres
        this.user = null;
        this.subscription = null;
        this.membership = null;
        this.benefit = null;
        this.payment = null;

    }

    public void handleRoutes(ActionEvent actionEvent) throws IOException {

        String id = ((Node) actionEvent.getSource()).getId();
        switch (id) {

            case "btnViewAllUsers" -> Routes.navigateToWithPrev(Routes.VIEW_ALL_USERS, Routes.PAYMENTS);
//            case "btnViewAllPayments" -> Routes.navigateToWithPrev(Routes.VIEW_ALL_PAYMENTS, Routes.PAYMENTS);

            default -> {
                resetValues();
                Routes.navigateTo(id);
            }
        }
    }

    public void handleSearch() {
    }

    public void handleNew() {
        if (user == null) {
            MessagePopup.showMessage("Usuario No Encontrado", "No se encontró el usuario.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            return;
        }

        if (subscription == null || membership == null || benefit == null) {
            MessagePopup.showMessage("Subscripción No Asociada", "Primero asocie una subscripción.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            btnNew.setDisable(true);
            return;
        }

        // Obtener tipo de pago desde el ComboBox
        String metodoSeleccionado = cBTypePayment.getValue();
        PaymentMethod metodo;

        switch (metodoSeleccionado) {
            case "Efectivo" -> metodo = PaymentMethod.CASH;
            case "Tarjeta" -> metodo = PaymentMethod.CARD;
            case "Transferencia" -> metodo = PaymentMethod.TRANSFER;
            case "No Especificado" -> metodo = PaymentMethod.OTHER;
            default -> {
                MessagePopup.showMessage("Tipo de pago inválido", "Selecciona un método válido.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
                return;
            }
        }


        boolean confirm = MessagePopup.showConfirm(
                "Estas Seguro de Agregar/Renovar",
                "Se Agregará o Renovará la membresía estas de acuerdo?",
                "Aceptar",
                Colors.GREEN_BOUTON,
                Colors.GREEN_TEXT,
                true
        );

        logger.info(String.valueOf(confirm));

        if (!confirm) {
            resetValues();
            return;
        }

        try {
            LocalDate nuevaFecha;
            LocalDate hoy = LocalDate.now();

            if (subscription.getEndDate() != null && subscription.getEndDate().isAfter(hoy)) {
                // 🔁 Renovación anticipada
                nuevaFecha = subscription.getEndDate().plusDays(membership.getDurationDays());
            } else {
                // 🔄 Membresía nueva o vencida
                subscription.setStartDate(hoy);
                nuevaFecha = hoy.plusDays(membership.getDurationDays());
            }

            subscription.setEndDate(nuevaFecha);
            subscription.setActive(true);
            subscriptionService.saveSubscription(subscription);

            Payment nuevoPago = new Payment(subscription, membership.getPrice(), Timestamp.valueOf(LocalDateTime.now()), metodo);
            paymentService.savePayment(nuevoPago);

            MessagePopup.showMessage("Pago Registrado", "El pago se registró correctamente.\nNueva vigencia hasta: " + nuevaFecha, "Cerrar", Colors.GREEN_BOUTON, Colors.GREEN_TEXT, false);
            resetValues();

        } catch (Exception e) {
            e.printStackTrace();
            MessagePopup.showMessage("Error al guardar", "Ocurrió un error al guardar el pago.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
        }
    }

    public static LocalDate calculateEndDate(LocalDate startDate, int durationDays) {
        return startDate.plusDays(durationDays - 1);
    }

    public void handleRevokeLastPayment() {
        if (payment == null || subscription == null || membership == null) {
            MessagePopup.showMessage("Sin datos", "No hay pago válido que se pueda revocar.", "Cerrar",
                    Colors.RED_BOUTON, Colors.RED_TEXT, false);
            return;
        }

        boolean confirm = MessagePopup.showConfirm("Confirmar Revocación",
                "¿Estás seguro de que quieres revocar el último pago?\nEsto restará " + membership.getDurationDays() + " días de la suscripción.",
                "Sí, revocar", Colors.RED_BOUTON, Colors.RED_TEXT, true);

        if (!confirm) return;

        try {
            LocalDate endDate = subscription.getEndDate();
            int dias = membership.getDurationDays();

            if (endDate == null) {
                MessagePopup.showMessage("Error", "La suscripción no tiene una fecha válida de vencimiento.", "Cerrar",
                        Colors.RED_BOUTON, Colors.RED_TEXT, false);
                return;
            }

            // Restar días completos pagados (ajustado si se usó -1 en la creación)
            LocalDate nuevaFecha = endDate.minusDays(dias + 1); // ✅ Restas días de membresía + 1 extra
            subscription.setEndDate(nuevaFecha);

            logger.info("Antes de verificar: " + subscription.toString());

            // Guardar y validar estado (automáticamente ajustará activo y confirmado si es necesario)
            subscription = subscriptionService.saveSubscription(subscription);

            logger.info("Después de verificar: " + subscription.toString());

            // Eliminar el pago asociado
            paymentService.deletePayment(payment.getId());

            MessagePopup.showMessage("Pago Revocado",
                    "El último pago ha sido eliminado.\nNueva fecha de vencimiento: " + nuevaFecha,
                    "Cerrar", Colors.GREEN_BOUTON, Colors.GREEN_TEXT, false);

            resetValues();

        } catch (Exception e) {
            e.printStackTrace();
            MessagePopup.showMessage("Error", "No se pudo revocar el pago.", "Cerrar",
                    Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
        }
    }

    public void handleUpdate() {
    }

    public void handleReset() {
    }

    private Optional<Subscription> getSubscription(Integer idUser) {
        return subscriptionService.findByUserId(idUser);
    }

    private void handleSearchUser() {

        if (id_User == null) {
            MessagePopup.showMessage("Usuario No Encontrado", "No pudo encontrarse el usuario.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            return;
        }


        subscriptionLoader.loadActiveByUserId(id_User).ifPresentOrElse(bundle -> {
            this.user = bundle.getUser();
            this.subscription = bundle.getSubscription();
            this.membership = bundle.getMembership();
            this.benefit = bundle.getBenefit();


            // luego setValues(), setTextFields(), etc.

            paymentService.findLatestByUserMembershipId(subscription.getId()).ifPresent(payment -> {
                this.payment = payment;
            });

            setValues();

        }, () -> {
            MessagePopup.showMessage("Subscripcion No Asociada", "Primero Asocie Una Subscripcion", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            resetValues();
        });

    }

    private String defaultIfNull(String value) {
        return value != null ? value : "";
    }

    private long getRemainingDays(LocalDate endDate) {
        LocalDate today = LocalDate.now();
        return !endDate.isAfter(today) ? 0 : ChronoUnit.DAYS.between(today, endDate);
    }

    private void setValues() {

        if (user == null) {
            MessagePopup.showMessage("Usuario No Encontrado", "No se encontro el usuario.", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            return;
        }

        if (subscription == null || membership == null || benefit == null) {
            MessagePopup.showMessage("Subscripcion No Asociada", "Primero Asocie Una Subscripcion", "Cerrar", Colors.RED_BOUTON, Colors.RED_TEXT, false);
            btnNew.setDisable(true);
            return;
        }

        tFName.setText(defaultIfNull(user.getName()));
        tFMembership.setText(defaultIfNull(membership.getName()));
        tFDays.setText(defaultIfNull(String.valueOf(membership.getDurationDays())));
        tFLastPaymentDate.setText("No Existe Pago");
        tFLastPaymentMethod.setText("No Existe Pago");
        tFDateExpired.setText("No Existe Pago");
        tFDaysLeft.setText("No Existe Pago");

        if (payment != null) {
            tFLastPaymentDate.setText(String.valueOf(payment.getPaymentDate()));
            tFLastPaymentMethod.setText(String.valueOf(payment.getPaymentMethod()));
            tFDateExpired.setText(String.valueOf(subscription.getEndDate()));
            tFDaysLeft.setText(String.valueOf(subscription != null && subscription.getEndDate() != null
                    ? getRemainingDays(subscription.getEndDate())
                    : 0));
        }
        logger.info(subscription.toString());
        // Estado de la suscripción
        if (subscription.getStartDate() == null || subscription.getEndDate() == null) {
            setMembershipState("Membresía ASOCIADA, NO PAGADA", "PAGAR MEMBRESRIA", true);
        } else if (subscription.getActive()) {
            setMembershipState("Membresía ACTIVA", "MEMBRESIA ACTIVA", true);
            btnNew.setText("Renovar Membresía");
            btnRevokeLastPayment.setVisible(payment != null);
        } else {
            setMembershipState("Membresía VENCIDA", "PAGAR MEMBRESIA", true);
            btnNew.setText("Renovar Membresía");
        }
    }

    private void setMembershipState(String labelText, String newSubText, boolean enableNew) {
        lbPayment.setText(labelText);
        btnNew.setText(newSubText);
        btnNew.setDisable(!enableNew);
    }

    @Override
    public void setId(IdInfo idInfo) {
        if (idInfo.getRoute().equals(Routes.VIEW_ALL_USERS)) {
            this.id_User = idInfo.getId();
            handleSearchUser();
        }
    }
}
