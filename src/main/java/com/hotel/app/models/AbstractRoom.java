package com.hotel.app.models;

import java.io.Serializable;

public abstract class AbstractRoom implements Serializable {
    private String roomNumber;
    private RoomType type;
    protected double price;
    private boolean isAvailable;
    private boolean isUnderService;
    protected boolean hasWiFi;
    protected boolean hasBreakfast;
    /** Free-text custom amenities (e.g. "AC, Mini Bar, Jacuzzi"). */
    private String customAmenities = "";
    
    public AbstractRoom() {}
    public AbstractRoom(String roomNumber, RoomType type, double price, boolean hasWiFi, boolean hasBreakfast) {
        this.roomNumber = roomNumber; 
        this.type = type; 
        this.price = price; 
        this.isAvailable = true; 
        this.isUnderService = false;
        this.hasWiFi = hasWiFi; 
        this.hasBreakfast = hasBreakfast;
    }
    public String getRoomNumber() { return roomNumber; } 
    public RoomType getType() { return type; }
    public double getPrice() { return price; } 
    
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    
    public boolean isUnderService() { return isUnderService; }
    public void setUnderService(boolean service) { this.isUnderService = service; }
    
    public boolean hasWiFi() { return hasWiFi; } 
    public boolean hasBreakfast() { return hasBreakfast; }
    
    public void setPrice(double price) { this.price = price; }
    public void setWifi(boolean wifi) { this.hasWiFi = wifi; }
    public void setBreakfast(boolean breakfast) { this.hasBreakfast = breakfast; }
    public String getCustomAmenities() { return customAmenities == null ? "" : customAmenities; }
    public void setCustomAmenities(String custom) { this.customAmenities = custom == null ? "" : custom.trim(); }

    public String getProvidedAmenities() {
        StringBuilder sb = new StringBuilder("TV");
        if (hasWiFi)     sb.append(", Free WiFi");
        if (hasBreakfast) sb.append(", Comp. Breakfast");
        String ca = getCustomAmenities();
        if (!ca.isEmpty()) sb.append(", ").append(ca);
        return sb.toString();
    }
    public abstract double calculateFinalPrice(); 
}
