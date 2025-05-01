package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.service.UserService;
import com.bmastersystemgym.system_gym_web_service.utils.IdInfo;
import com.bmastersystemgym.system_gym_web_service.utils.Routes;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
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
public class ViewAllUsersController implements Initializable, HasPrevRoute {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, Integer> colId;

    @FXML
    private TableColumn<User, String> colName;

    @FXML
    private TableColumn<User, String> colEmail;

    @FXML
    private TableColumn<User, String> colPhone;

    @FXML
    private TableColumn<User, String> colDate;

    @Autowired
    UserService userService;

    private ObservableList<User> userObservableList;

    private String prevRoute;

    @Override
    public void setPrevRoute(String prevRoute) {
        this.prevRoute = prevRoute;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Configurar columnas
        colId.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colName.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getName()));
        colEmail.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmail()));
        colPhone.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPhone()));
        colDate.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getRegistrationDate().toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        ));

        // Cargar usuarios
        List<User> users = userService.getAllUsers();
        userObservableList = FXCollections.observableArrayList(users);
        userTable.setItems(userObservableList);

        // Filtro de búsqueda
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            filterUsers(newText);
        });

        userTable.setRowFactory(tv -> {
            TableRow<User> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    User selectedUser = row.getItem();

                    Integer userId = selectedUser.getId();

                    IdInfo userInfo = new IdInfo(userId, Routes.VIEW_ALL_USERS);

                    // Navegar a la vista de edición
                    try {
                        if(prevRoute != null)
                            Routes.navigateTo("-", prevRoute, userInfo);
                        else
                            Routes.navigateTo("-", Routes.USERS, userInfo); // o el nuevo método que armes
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
            return row;
        });
    }

    private void filterUsers(String query) {
        if (query == null || query.trim().isEmpty()) {
            userTable.setItems(userObservableList);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            List<User> filtered = userObservableList.stream()
                    .filter(user -> user.getName().toLowerCase().contains(lowerCaseQuery))
                    .collect(Collectors.toList());

            userTable.setItems(FXCollections.observableArrayList(filtered));
        }
    }

    @FXML
    private void handleRoutesImages(MouseEvent event) throws IOException {
        Node clickedNode = (Node) event.getSource();
        String id = clickedNode.getId();

        if( id.equals("imgBack")) {
            Routes.navigateTo(id, Routes.USERS);
            return;
        }

        Routes.navigateTo(id);
    }
}
