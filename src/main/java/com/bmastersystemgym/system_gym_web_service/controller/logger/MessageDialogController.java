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
    private Button btnClose;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }

    public void setData(String message, String btnColor, String lFieldColor) {
        btnClose.setStyle("-fx-background-color:" + btnColor + "; -fx-text-fill: white;");
        lBMessage.setStyle("-fx-text-fill:" + lFieldColor);
        lBMessage.setText(message);
    }

    public void handleClose(ActionEvent actionEvent) {
        Stage stage = (Stage) lBMessage.getScene().getWindow();
        stage.close();
    }

}
