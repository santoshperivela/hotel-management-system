package com.hotel.app.models;

import java.io.Serializable;

public class BookingPair<T, U> implements Serializable {
    private T customer; private U room;
    public BookingPair(T c, U r) { customer = c; room = r; }
    public T getCustomer() { return customer; } 
    public U getRoom() { return room; }
}
