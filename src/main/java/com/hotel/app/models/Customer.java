package com.hotel.app.models;

import java.io.Serializable;
import java.time.LocalDate;

public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name, contact, altContact, email, city, roomNumber;
    private String idNumber, idProofPath;
    private LocalDate checkIn, checkOut;
    private double totalBill;

    public Customer(String n, String c, String alt, String e, String cit,
            LocalDate in, LocalDate out, double bill, String r) {
        this(n, c, alt, e, cit, in, out, bill, r, "", "");
    }

    public Customer(String n, String c, String alt, String e, String cit,
            LocalDate in, LocalDate out, double bill, String r,
            String idNumber, String idProofPath) {
        name = n;
        contact = c;
        altContact = alt;
        email = e;
        city = cit;
        checkIn = in;
        checkOut = out;
        totalBill = bill;
        roomNumber = r;
        this.idNumber = idNumber == null ? "" : idNumber;
        this.idProofPath = idProofPath == null ? "" : idProofPath;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public void setAltContact(String altContact) {
        this.altContact = altContact;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public String getAltContact() {
        return altContact;
    }

    public String getCity() {
        return city;
    }

    public String getEmail() {
        return email;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public double getTotalBill() {
        return totalBill;
    }

    public String getIdNumber() {
        return idNumber == null ? "" : idNumber;
    }

    public String getIdProofPath() {
        return idProofPath == null ? "" : idProofPath;
    }
}
