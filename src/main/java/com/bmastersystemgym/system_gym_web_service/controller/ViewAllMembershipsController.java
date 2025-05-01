package com.bmastersystemgym.system_gym_web_service.controller;

import com.bmastersystemgym.system_gym_web_service.modelo.Benefit;
import com.bmastersystemgym.system_gym_web_service.modelo.Membership;
import com.bmastersystemgym.system_gym_web_service.modelo.User;
import com.bmastersystemgym.system_gym_web_service.modelo.utils.MembershipWithBenefit;
import com.bmastersystemgym.system_gym_web_service.service.MembershipService;
import com.bmastersystemgym.system_gym_web_service.utils.BooleanOption;
import com.bmastersystemgym.system_gym_web_service.utils.IdInfo;
import com.bmastersystemgym.system_gym_web_service.utils.Routes;
import javafx.beans.property.*;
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
public class ViewAllMembershipsController implements Initializable, HasPrevRoute {

    @FXML
    private TextField searchField;

    @FXML
    private TableView<MembershipWithBenefit> membershipTable;

    @FXML
    private TableColumn<MembershipWithBenefit, Integer> colId;

    @FXML
    private TableColumn<MembershipWithBenefit, String> colName;

    @FXML
    private TableColumn<MembershipWithBenefit, Double> colPrice;

    @FXML
    private TableColumn<MembershipWithBenefit, Integer> colDurationDays;

    @FXML
    private TableColumn<MembershipWithBenefit, String> colLast_update_date;

    // Campos de Benefit
    @FXML
    private TableColumn<MembershipWithBenefit, String> colDiscounts;

    @FXML
    private TableColumn<MembershipWithBenefit, Integer> colClasses;

    @FXML
    private TableColumn<MembershipWithBenefit, String> colVip;

    private String prevRoute;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getMembership().getId()).asObject());
        colName.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMembership().getName()));
        colPrice.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getMembership().getPrice()).asObject());
        colDurationDays.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getMembership().getDurationDays()).asObject());
        colLast_update_date.setCellValueFactory(cellData -> new SimpleStringProperty(
                cellData.getValue().getMembership().getLastUpdateDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        ));

        // Ahora los de Benefit
//        colDiscounts.setCellValueFactory(cellData -> new SimpleBooleanProperty(cellData.getValue().getBenefit().getAccessToDiscountedProducts()));
//        colVip.setCellValueFactory(cellData -> new SimpleBooleanProperty(cellData.getValue().getBenefit().getAccessToPremiumArea()));

        colDiscounts.setCellValueFactory(cellData -> {
            boolean access = cellData.getValue().getBenefit().getAccessToDiscountedProducts();
            return new SimpleStringProperty(access ? "Sí" : "No");
        });

        colVip.setCellValueFactory(cellData -> {
            boolean access = cellData.getValue().getBenefit().getAccessToPremiumArea();
            return new SimpleStringProperty(access ? "Sí" : "No");
        });

//        colDiscounts.setCellValueFactory(cellData -> {
//            boolean access = cellData.getValue().getBenefit().getAccessToDiscountedProducts();
//            return new SimpleObjectProperty<>(new BooleanOption(access, access ? "Yes" : "No"));
//        });
        colClasses.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getBenefit().getFreeClasses()).asObject());

//        colVip.setCellValueFactory(cellData -> {
//            boolean access = cellData.getValue().getBenefit().getAccessToDiscountedProducts();
//            return new SimpleObjectProperty<>(new BooleanOption(access, access ? "Yes" : "No"));
//        });


        // Cargar usuarios
        List<MembershipWithBenefit> memberships = membershipService.getAllMembershipsWithBenefit();
        membershipObservableList = FXCollections.observableArrayList(memberships);
        membershipTable.setItems(membershipObservableList);

        // Filtro de búsqueda
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            filterMemberships(newText);
        });

        membershipTable.setRowFactory(tv -> {
            TableRow<MembershipWithBenefit> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Membership selectedMembership = row.getItem().getMembership();

                    Integer membershipId = selectedMembership.getId();

                    IdInfo membershipInfo = new IdInfo(membershipId, Routes.VIEW_ALL_MEMBERSHIPS);

                    try {
                        if(prevRoute != null)
                            Routes.navigateTo("-", prevRoute, membershipInfo);
                        else
                            Routes.navigateTo("-", Routes.MEMBERSHIPS, membershipInfo);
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

    private ObservableList<MembershipWithBenefit> membershipObservableList;

    private void filterMemberships(String query) {
        if (query == null || query.trim().isEmpty()) {
            membershipTable.setItems(membershipObservableList);
        } else {
            String lowerCaseQuery = query.toLowerCase();
            List<MembershipWithBenefit> filtered = membershipObservableList.stream()
                    .filter(membershipWithBenefit -> membershipWithBenefit.getMembership().getName().toLowerCase().contains(lowerCaseQuery))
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

    @Override
    public void setPrevRoute(String prevRoute) {
        this.prevRoute = prevRoute;
    }
}
