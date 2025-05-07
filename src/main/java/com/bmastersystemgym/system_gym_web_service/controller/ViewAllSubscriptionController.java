package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.utils.MembershipWithBenefit;
import com.bmastersystemgym.system_gym_web_service.modelo.utils.SubscriptionFullView;
import com.bmastersystemgym.system_gym_web_service.service.SubscriptionService;
import com.bmastersystemgym.system_gym_web_service.utils.IdInfo;
import com.bmastersystemgym.system_gym_web_service.utils.Routes;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.MouseEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

@Component
public class ViewAllSubscriptionController implements Initializable, HasPrevRoute {

    @FXML
    private TableView<SubscriptionFullView> userTable;

    @FXML
    private TableColumn<SubscriptionFullView, Integer> colId;

    @FXML
    private TableColumn<SubscriptionFullView, Integer> colIdUser;

    @FXML
    private TableColumn<SubscriptionFullView, String> colNameUser;

    @FXML
    private TableColumn<SubscriptionFullView, String> colMembership;

    @FXML
    private TableColumn<SubscriptionFullView, Double> colPrice;

    @FXML
    private TableColumn<SubscriptionFullView, String> colIsActive;

    @Autowired
    private SubscriptionService subscriptionService;

    @FXML
    private TableView<MembershipWithBenefit> membershipTable;

    private String prevRoute = null;

    @Override
    public void initialize(URL location, ResourceBundle resources){
        // Configurar columnas
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getSubscription().getId()).asObject());
        colIdUser.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getUser().getId()).asObject());
        colNameUser.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getUser().getName()));
        colMembership.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMembership().getName()));
        colPrice.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getMembership().getPrice()).asObject());
        colIsActive.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSubscription().getActive() ? "Sí" : "No"));

        // Obtener todas las suscripciones completas (user + membership + benefit)
        List<SubscriptionFullView> data = subscriptionService.getAllFullSubscriptions();
        userTable.getItems().setAll(data);

        // Acción al hacer doble clic
        userTable.setRowFactory(tv -> {
            TableRow<SubscriptionFullView> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Integer subcriptionId = row.getItem().getSubscription().getId();
                    IdInfo subscriptionInfo = new IdInfo(subcriptionId, Routes.VIEW_ALL_SUBSCRIPTIONS);

                    try {
                        if(prevRoute != null)
                            Routes.navigateTo("-", prevRoute, subscriptionInfo);
                        else
                            Routes.navigateTo("-", Routes.SUBSCRIPTION, subscriptionInfo);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
            return row;
        });
    }


    @FXML
    private void handleRoutesImages(MouseEvent event) throws IOException {
        Node clickedNode = (Node) event.getSource();
        String id = clickedNode.getId();

        if( id.equals("imgBack")) {
            Routes.navigateTo("-", this.prevRoute);
            return;
        }

        Routes.navigateTo(id);
    }


    @Override
    public void setPrevRoute(String route) {
        this.prevRoute = route;
    }
}
