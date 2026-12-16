package com.hotel.app.fx;

import com.hotel.app.models.AbstractRoom;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;

public class RoomFX {
    private SimpleStringProperty roomNumber, type, status, wifi, breakfast; 
    private SimpleDoubleProperty price;
    
    public RoomFX(AbstractRoom r) {
        roomNumber = new SimpleStringProperty(r.getRoomNumber()); 
        type = new SimpleStringProperty(r.getType().name());
        price = new SimpleDoubleProperty(r.getPrice()); 
        
        String currentStatus = r.isUnderService() ? "Under Service" : (r.isAvailable() ? "Available" : "Occupied");
        status = new SimpleStringProperty(currentStatus);
        
        wifi = new SimpleStringProperty(r.hasWiFi() ? "Yes" : "No"); 
        breakfast = new SimpleStringProperty(r.hasBreakfast() ? "Yes" : "No");
    }
    public String getRoomNumber() { return roomNumber.get(); } 
    public String getType() { return type.get(); }
    public double getPrice() { return price.get(); } 
    public String getStatus() { return status.get(); }
    public String getWifi() { return wifi.get(); } 
    public String getBreakfast() { return breakfast.get(); }
    public String getAmenities() {
        String a = "TV";
        if ("Yes".equals(wifi.get())) a += ", WiFi";
        if ("Yes".equals(breakfast.get())) a += ", Breakfast";
        return a;
    }
}
