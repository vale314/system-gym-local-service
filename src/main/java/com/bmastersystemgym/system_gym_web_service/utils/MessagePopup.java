package com.bmastersystemgym.system_gym_web_service.utils;

import com.bmastersystemgym.system_gym_web_service.controller.logger.MessageDialogController;
import com.bmastersystemgym.system_gym_web_service.presentation.GymSystemFX;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MessagePopup {

    public static void showMessage(String title, String message, String btnColor, String lFieldColor) {

        try {
            FXMLLoader loader = new FXMLLoader(MessagePopup.class.getResource(Routes.MESSAGE_DIALOG));
            loader.setControllerFactory(GymSystemFX.applicationContext::getBean); // si usas Spring
            Parent root = loader.load();

            MessageDialogController controller = loader.getController();
            controller.setData(message, btnColor, lFieldColor);

            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setTitle(title);
            dialogStage.setScene(new Scene(root));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();

        } catch (Exception e) {
            System.err.println("No se pudo mostrar el error: " + e.getMessage());
        }
    }
}
