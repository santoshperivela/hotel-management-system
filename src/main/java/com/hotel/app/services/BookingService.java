package com.hotel.app.services;

import com.hotel.app.fx.CustomerFX;
import com.hotel.app.models.AbstractRoom;
import com.hotel.app.models.BookingPair;
import com.hotel.app.models.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;

public class BookingService {
    private List<BookingPair<Customer, AbstractRoom>> activeBookings = new ArrayList<>();
    private ObservableList<CustomerFX> customerObservableList = FXCollections.observableArrayList();

    public List<BookingPair<Customer, AbstractRoom>> getActiveBookings() { return activeBookings; }
    public ObservableList<CustomerFX> getCustomerObservableList() { return customerObservableList; }

    public void addBooking(BookingPair<Customer, AbstractRoom> pair) {
        activeBookings.add(pair);
        customerObservableList.add(new CustomerFX(pair.getCustomer()));
    }
    
    public void removeBooking(BookingPair<Customer, AbstractRoom> pair) {
        activeBookings.remove(pair);
        customerObservableList.removeIf(c -> c.getRoomNumber().equals(pair.getRoom().getRoomNumber()));
    }
    
    public void refreshCustomerList() {
        customerObservableList.clear();
        for (BookingPair<Customer, AbstractRoom> pair : activeBookings) {
            customerObservableList.add(new CustomerFX(pair.getCustomer()));
        }
    }
}
