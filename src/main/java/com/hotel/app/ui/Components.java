package com.hotel.app.ui;

import com.hotel.app.fx.CustomerFX;
import com.hotel.app.fx.RoomFX;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class Components {

    public static TableView<RoomFX> createRoomTable(ObservableList<RoomFX> roomObservableList) {
        TableView<RoomFX> t = new TableView<>(roomObservableList);
        TableColumn<RoomFX, String> c1 = new TableColumn<>("Room"); 
        c1.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<RoomFX, String> c2 = new TableColumn<>("Type"); 
        c2.setCellValueFactory(new PropertyValueFactory<>("type"));
        TableColumn<RoomFX, Double> c3 = new TableColumn<>("Price"); 
        c3.setCellValueFactory(new PropertyValueFactory<>("price"));
        TableColumn<RoomFX, String> c4 = new TableColumn<>("WiFi"); 
        c4.setCellValueFactory(new PropertyValueFactory<>("wifi"));
        TableColumn<RoomFX, String> c5 = new TableColumn<>("Breakfast"); 
        c5.setCellValueFactory(new PropertyValueFactory<>("breakfast"));
        TableColumn<RoomFX, String> c6 = new TableColumn<>("Status"); 
        c6.setCellValueFactory(new PropertyValueFactory<>("status"));
        t.getColumns().addAll(c1, c2, c3, c4, c5, c6); 
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return t;
    }

    public static TableView<CustomerFX> createCustomerTable(ObservableList<CustomerFX> customerObservableList) {
        TableView<CustomerFX> t = new TableView<>(customerObservableList);
        
        TableColumn<CustomerFX, String> c1 = new TableColumn<>("Name"); 
        c1.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<CustomerFX, String> cContact = new TableColumn<>("Contact"); 
        cContact.setCellValueFactory(new PropertyValueFactory<>("contact"));
        TableColumn<CustomerFX, String> c2 = new TableColumn<>("Email"); 
        c2.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<CustomerFX, String> c3 = new TableColumn<>("Room"); 
        c3.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        TableColumn<CustomerFX, String> c4 = new TableColumn<>("In"); 
        c4.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        TableColumn<CustomerFX, String> c5 = new TableColumn<>("Out"); 
        c5.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        TableColumn<CustomerFX, Double> c6 = new TableColumn<>("Est. Bill"); 
        c6.setCellValueFactory(new PropertyValueFactory<>("totalBill"));
        
        t.getColumns().addAll(c1, cContact, c2, c3, c4, c5, c6); 
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return t;
    }
}
