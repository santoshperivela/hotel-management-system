package com.hotel.app.models;

public class StandardRoom extends AbstractRoom {
    public StandardRoom(String rNo, RoomType t, double p, boolean w, boolean b) { 
        super(rNo, t, p, w, b); 
    }
    @Override 
    public double calculateFinalPrice() { return price; }
}
