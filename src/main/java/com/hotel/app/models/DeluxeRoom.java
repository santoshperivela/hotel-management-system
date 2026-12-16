package com.hotel.app.models;

public class DeluxeRoom extends AbstractRoom {
    private boolean hasBalcony;
    public DeluxeRoom(String rNo, RoomType t, double p, boolean w, boolean b, boolean balc) { 
        super(rNo, t, p, w, b); 
        this.hasBalcony = balc; 
    }
    @Override 
    public double calculateFinalPrice() { return price + 500; }
    @Override 
    public String getProvidedAmenities() { 
        return super.getProvidedAmenities() + ", Mini Fridge" + (hasBalcony ? ", Balcony" : ""); 
    }
}
