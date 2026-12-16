package com.hotel.app.services;

import java.io.Serializable;
import java.time.LocalDate;

public class CompletedBooking implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String roomNumber;
    private final String guestName;
    private final LocalDate checkOutDate;
    private final double finalBill;

    public CompletedBooking(String roomNumber, String guestName,
            LocalDate checkOutDate, double finalBill) {
        this.roomNumber = roomNumber;
        this.guestName = guestName;
        this.checkOutDate = checkOutDate;
        this.finalBill = finalBill;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getGuestName() {
        return guestName;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public double getFinalBill() {
        return finalBill;
    }
}
