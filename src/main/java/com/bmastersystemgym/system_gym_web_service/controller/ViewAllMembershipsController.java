package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.service.MembershipService;
import com.bmastersystemgym.system_gym_web_service.utils.Routes;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

@Component
public class ViewAllMembershipsController implements Initializable {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Membership> membershipTable;

    @FXML
    private TableColumn<Membership, Integer> colId;

    @FXML
    private TableColumn<Membership, String> colName;

    @FXML
    private TableColumn<Membership, Double> colPrice;

    @FXML
    private TableColumn<Membership, Integer> colDurationDays;

    @FXML
    private TableColumn<Membership, String> colLast_update_date;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Configurar columnas
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colName.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));
        colPrice.setCellValueFactory(cellData -> new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getPrice()).asObject());
        colDurationDays.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getDurationDays()).asObject());
        colLast_update_date.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getLastUpdateDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        ));

        // Cargar usuarios
        List<Membership> memberships = membershipService.getAllMemberships();
        membershipObservableList = FXCollections.observableArrayList(memberships);
        membershipTable.setItems(membershipObservableList);

        // Filtro de búsqueda
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            filterMemberships(newText);
        });

        membershipTable.setRowFactory(tv -> {
            TableRow<Membership> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Membership selectedMembership = row.getItem();
                    Integer membershipId = selectedMembership.getId();

                    try {
                        Routes.navigateTo("-", Routes.MEMBERSHIPS, membershipId);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
            return row;
        });
    }

    @Autowired
    MembershipService membershipService;

    private ObservableList<Membership> membershipObservableList;

    private void filterMemberships(String query) {
        if (query == null || query.trim().isEmpty()) {
            membershipTable.setItems(membershipObservableList);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            List<Membership> filtered = membershipObservableList.stream()
                    .filter(membership -> membership.getName().toLowerCase().contains(lowerCaseQuery))
                    .collect(Collectors.toList());

            membershipTable.setItems(FXCollections.observableArrayList(filtered));
        }
    }

    @FXML
    private void handleRoutesImages(MouseEvent event) throws IOException {
        Node clickedNode = (Node) event.getSource();
        String id = clickedNode.getId();

        if( id.equals("imgBack")) {
            Routes.navigateTo(id, Routes.MEMBERSHIPS);
            return;
        }

        Routes.navigateTo(id);
    }
}
