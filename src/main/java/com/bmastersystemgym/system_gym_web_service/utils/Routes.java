package com.bmastersystemgym.system_gym_web_service.utils;

import com.bmastersystemgym.system_gym_web_service.presentation.GymSystemFX;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;

public class Routes {

    // === Rutas FXML ===
    public static final String VIEW_ALL_USERS = "/templates/viewAllUsers.fxml";
    public static final String DASHBOARD = "/templates/dashboard.fxml";
    public static final String CHARTS = "/templates/charts.fxml";
    public static final String USERS = "/templates/users.fxml";
    public static final String MEMBERSHIPS = "/templates/memberships.fxml";
    public static final String ATTENDANCES = "/templates/attendances.fxml";
    public static final String EMPLOYEES = "/templates/employees.fxml";
    public static final String PAYMENTS = "/templates/payments.fxml";
    public static final String PRODUCTS = "/templates/products.fxml";
    public static final String SALES = "/templates/sales.fxml";
    public static final String SETTINGS = "/templates/settings.fxml";
    public static final String INDEX = "/templates/index.fxml";

    public static final String MESSAGE_DIALOG = "/templates/logger/messageDialog.fxml";

    private static final Logger logger = LoggerFactory.getLogger(Routes.class);

    private static ConfigurableApplicationContext context;

    // Método para establecer el ApplicationContext desde GymSystemFX
    public static void setApplicationContext(ConfigurableApplicationContext ctx) {
        context = ctx;
    }

    // Método principal para navegar usando el ID de un botón o imagen
    public static void navigateTo(String routeId) throws IOException {
        String fxmlPath = resolveRoute(routeId);
        changeScene(fxmlPath);
    }

    public static void navigateTo(String routeId, String fallback) throws IOException {
        // Puedes implementar una lógica de fallback si lo deseas
        changeScene(fallback);
    }

    // Método que resuelve qué ruta cargar según el ID del botón
    private static String resolveRoute(String routeId) {
        return switch (routeId) {
            case "btnViewAllUsers" -> VIEW_ALL_USERS;
            case "imgMain", "imgLogo" -> DASHBOARD;
            case "btnCharts" -> CHARTS;
            case "btnUsers" -> USERS;
            case "btnMemberships" -> MEMBERSHIPS;
            case "btnAttendances" -> ATTENDANCES;
            case "btnEmployees" -> EMPLOYEES;
            case "btnPayments" -> PAYMENTS;
            case "btnProducts" -> PRODUCTS;
            case "btnSales" -> SALES;
            case "btnSettings" -> SETTINGS;
            case "btnLogout" -> INDEX;
            default -> DASHBOARD;
        };
    }

    // Cargar y mostrar una escena usando Spring
    public static void changeScene(String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(Routes.class.getResource(fxmlPath));

        // 👇 Aquí usamos el ApplicationContext
        loader.setControllerFactory(GymSystemFX.applicationContext::getBean);

        Parent root = loader.load();

        Stage stage = GymSystemFX.getMainStage(); // Asegúrate de que este método exista
        stage.setScene(new Scene(root));
        stage.show();

    }

    // Método para abrir una nueva ventana (nuevo Stage)
    public static void openNewWindow(String fxmlPath, String title) throws IOException {
        FXMLLoader loader = new FXMLLoader(Routes.class.getResource(fxmlPath));
        loader.setControllerFactory(context::getBean);
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(new Scene(root));
        stage.show();
    }
}
