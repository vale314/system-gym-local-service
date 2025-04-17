package com.bmastersystemgym.system_gym_web_service.controller.logger;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.ResourceBundle;

@Component
public class MessageDialogController implements Initializable {

    @FXML
    private Label lBMessage;

    @FXML
    private Button btnAccept;

    @FXML
    private Button btnCancel;

    private Stage dialogStage;
    private boolean userConfirmed = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        btnCancel.setVisible(false);
    }

    public void setData(String message, String text, String btnColor, String lFieldColor, boolean fullBoutons) {
        lBMessage.setStyle("-fx-text-fill:" + lFieldColor);
        lBMessage.setText(message);
        btnCancel.setVisible(fullBoutons);

        btnAccept.setText(text);
        btnAccept.setStyle("-fx-background-color:" + btnColor + "; -fx-text-fill: white;");
        btnAccept.setStyle("-fx-background-color:" + btnColor + "; -fx-text-fill: white;");
        btnAccept.setStyle("-fx-background-color:" + btnColor + "; -fx-text-fill: white;");
    }

    public void setDialogStage(Stage stage) {
        this.dialogStage = stage;
    }

    public boolean getUserConfirmed() {
        return userConfirmed;
    }


    public void handleClose(ActionEvent actionEvent) {
        Stage stage = (Stage) lBMessage.getScene().getWindow();
        stage.close();
    }


    public void handleAccept(ActionEvent actionEvent) {
        userConfirmed = true;
        dialogStage.close();
    }

    public void handleCancel(ActionEvent actionEvent) {
        userConfirmed = false;
        dialogStage.close();
    }
}
