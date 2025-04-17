package com.bmastersystemgym.system_gym_web_service.utils;

import com.bmastersystemgym.system_gym_web_service.controller.logger.MessageDialogController;
import com.bmastersystemgym.system_gym_web_service.presentation.GymSystemFX;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MessagePopup {

    public static void showMessage(String title, String message, String text, String btnColor, String lFieldColor, boolean fullBoutons) {
        try {
            FXMLLoader loader = new FXMLLoader(MessagePopup.class.getResource(Routes.MESSAGE_DIALOG));
            loader.setControllerFactory(GymSystemFX.applicationContext::getBean);
            Parent root = loader.load();

            MessageDialogController controller = loader.getController();
            controller.setData(message, text, btnColor, lFieldColor, fullBoutons);

            Stage dialogStage = new Stage();
            controller.setDialogStage(dialogStage); // importante para que el controlador pueda cerrarlo

            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setTitle(title);
            dialogStage.setScene(new Scene(root));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();

        } catch (Exception e) {
            System.err.println("No se pudo mostrar el error: " + e.getMessage());
        }
    }

    public static boolean showConfirm(String title, String message, String text, String btnColor, String lFieldColor, boolean fullBoutons) {
        try {
            FXMLLoader loader = new FXMLLoader(MessagePopup.class.getResource(Routes.MESSAGE_DIALOG));
            loader.setControllerFactory(GymSystemFX.applicationContext::getBean);
            Parent root = loader.load();

            MessageDialogController controller = loader.getController();
            controller.setData(message, text, btnColor, lFieldColor, fullBoutons);

            Stage dialogStage = new Stage();
            controller.setDialogStage(dialogStage); // para poder cerrarlo desde el controlador

            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setTitle(title);
            dialogStage.setScene(new Scene(root));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();

            return controller.getUserConfirmed();

        } catch (IOException e) {
            System.err.println("No se pudo mostrar el diálogo de confirmación: " + e.getMessage());
            return false;
        }
    }
}
