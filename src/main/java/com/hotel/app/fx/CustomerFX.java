package com.hotel.app.fx;

import com.hotel.app.models.Customer;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;

public class CustomerFX {
    private SimpleStringProperty name, contact, email, roomNumber, checkIn, checkOut;
    private SimpleStringProperty idNumber, idProofPath;
    private SimpleDoubleProperty totalBill;

    public CustomerFX(Customer c) {
        name       = new SimpleStringProperty(c.getName());
        contact    = new SimpleStringProperty(c.getContact());
        email      = new SimpleStringProperty(c.getEmail());
        roomNumber = new SimpleStringProperty(c.getRoomNumber());
        checkIn    = new SimpleStringProperty(c.getCheckIn().toString());
        checkOut   = new SimpleStringProperty(c.getCheckOut().toString());
        totalBill  = new SimpleDoubleProperty(c.getTotalBill());
        idNumber   = new SimpleStringProperty(c.getIdNumber());
        idProofPath= new SimpleStringProperty(c.getIdProofPath());
    }

    public String getName()        { return name.get(); }
    public String getContact()     { return contact.get(); }
    public String getEmail()       { return email.get(); }
    public String getRoomNumber()  { return roomNumber.get(); }
    public String getCheckIn()     { return checkIn.get(); }
    public String getCheckOut()    { return checkOut.get(); }
    public double getTotalBill()   { return totalBill.get(); }
    public String getIdNumber()    { return idNumber.get(); }
    public String getIdProofPath() { return idProofPath.get(); }
}
