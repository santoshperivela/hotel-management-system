package com.hotel.app.controllers;

import com.hotel.app.MainApp;
import com.hotel.app.fx.CustomerFX;
import com.hotel.app.models.AbstractRoom;
import com.hotel.app.models.BookingPair;
import com.hotel.app.models.Customer;
import com.hotel.app.services.ActivityService;
import com.hotel.app.services.BookingService;
import com.hotel.app.services.LogService;
import com.hotel.app.services.RevenueService;
import com.hotel.app.services.RoomService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class StaffDashboardController {

    private MainApp mainApp;
    private RoomService roomService;
    private BookingService bookingService;

    public StaffDashboardController(MainApp mainApp, RoomService roomService, BookingService bookingService) {
        this.mainApp = mainApp;
        this.roomService = roomService;
        this.bookingService = bookingService;
    }

    public RoomService getRoomService() { return roomService; }
    public BookingService getBookingService() { return bookingService; }
    
    public String getCurrentlyLoggedInUser() {
        return mainApp.getCurrentlyLoggedInUser();
    }
    
    public void logout(javafx.stage.Stage stage) {
        mainApp.showLoginScreen(stage);
    }
    
    public String bookRoom(String name, String contact, String altContact, String email, String city,
                           LocalDate checkIn, LocalDate checkOut, String roomSelection,
                           String idNumber, String idProofPath) {
        if (name.isEmpty() || email.isEmpty() || roomSelection == null) {
            return "Name, Email, and Room are mandatory!";
        }
        if (checkIn.isBefore(LocalDate.now())) {
            return "Check-In date cannot be in the past.";
        }
        long days = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (days <= 0) {
            return "Check-out must be strictly after check-in.";
        }

        String rNo = extractRoomNo(roomSelection);
        AbstractRoom room = roomService.getRoomMap().get(rNo);
        if (room == null) return "Room not found.";

        // Date-based conflict check
        if (!isRoomAvailableForDates(room, checkIn, checkOut)) {
            return "Room " + rNo + " is already booked for the selected dates. Please choose different dates or a different room.";
        }

        double initialBill = days * room.calculateFinalPrice();

        Customer cust = new Customer(name, contact, altContact, email, city,
                checkIn, checkOut, initialBill, rNo, idNumber, idProofPath);
        bookingService.addBooking(new BookingPair<>(cust, room));

        // Only mark unavailable if booking starts today
        if (!checkIn.isAfter(LocalDate.now())) {
            room.setAvailable(false);
        }
        roomService.refreshRoomList();

        LogService.getInstance().log(getCurrentlyLoggedInUser(), "Booked Room " + rNo
                + " (" + checkIn + " → " + checkOut + ") | ID: "
                + (idNumber.isBlank() ? "N/A" : idNumber));

        // ── Auto-schedule Cleaning activity (PENDING) on every booking ──
        ActivityService.getInstance().scheduleActivity(
                rNo,
                com.hotel.app.models.RoomActivity.ActivityType.CLEANING,
                getCurrentlyLoggedInUser());

        return null;
    }

    /** Legacy overload — no ID fields (backward compatibility). */
    public String bookRoom(String name, String contact, String altContact, String email, String city,
                           LocalDate checkIn, LocalDate checkOut, String roomSelection) {
        return bookRoom(name, contact, altContact, email, city, checkIn, checkOut, roomSelection, "", "");
    }
    
    public double calculateInitialBill(LocalDate checkIn, LocalDate checkOut, String roomSelection) {
        long days = ChronoUnit.DAYS.between(checkIn, checkOut);
        String rNo = extractRoomNo(roomSelection);
        AbstractRoom room = roomService.getRoomMap().get(rNo);
        return days * room.calculateFinalPrice();
    }

    public BookingPair<Customer, AbstractRoom> getBookingByRoom(String cRoom) {
        return bookingService.getActiveBookings().stream()
            .filter(p -> p.getRoom().getRoomNumber().equals(cRoom))
            .findFirst().orElse(null);
    }
    
    /** @param extraCharge  Pre-confirmed overstay charge (0 if standard checkout). */
    public void processCheckout(BookingPair<Customer, AbstractRoom> pairToRemove,
                                boolean hasOverstayed, double extraCharge) {
        double finalBill = pairToRemove.getCustomer().getTotalBill() + extraCharge;

        bookingService.removeBooking(pairToRemove);
        pairToRemove.getRoom().setAvailable(true);
        roomService.refreshRoomList();

        // ── Record revenue ONLY at checkout ──────────────────────────────
        RevenueService.getInstance().recordCheckout(
                pairToRemove.getRoom().getRoomNumber(),
                pairToRemove.getCustomer().getName(),
                finalBill);

        String logMsg = hasOverstayed
                ? "Checked Out Room " + pairToRemove.getRoom().getRoomNumber()
                  + " with overstay charge \u20B9" + String.format("%.0f", extraCharge)
                  + " (Total: \u20B9" + String.format("%.0f", finalBill) + ")"
                : "Checked Out Room " + pairToRemove.getRoom().getRoomNumber()
                  + " (Total: \u20B9" + String.format("%.0f", finalBill) + ")";
        LogService.getInstance().log(getCurrentlyLoggedInUser(), logMsg);
    }

    /** Legacy overload kept for backward compatibility — assumes extraCharge from room price. */
    public void processCheckout(BookingPair<Customer, AbstractRoom> pairToRemove, boolean hasOverstayed) {
        double extra = hasOverstayed ? pairToRemove.getRoom().calculateFinalPrice() / 2.0 : 0;
        processCheckout(pairToRemove, hasOverstayed, extra);
    }

    public void updateCustomerDetails(Customer cust, String name, String contact, String alt, String email, String city, int listIndex) {
        cust.setName(name);
        cust.setContact(contact);
        cust.setAltContact(alt);
        cust.setEmail(email);
        cust.setCity(city);
        
        LogService.getInstance().log(getCurrentlyLoggedInUser(), "Updated Guest in Room " + cust.getRoomNumber());
        bookingService.getCustomerObservableList().set(listIndex, new CustomerFX(cust));
    }

    /**
     * Returns true if no existing booking for this room overlaps with [newIn, newOut).
     * Overlap condition: NOT (newOut <= existingIn  OR  newIn >= existingOut)
     */
    public boolean isRoomAvailableForDates(AbstractRoom room, LocalDate newIn, LocalDate newOut) {
        if (room.isUnderService()) return false;
        return bookingService.getActiveBookings().stream()
                .filter(p -> p.getRoom().getRoomNumber().equals(room.getRoomNumber()))
                .noneMatch(p -> {
                    LocalDate exIn  = p.getCustomer().getCheckIn();
                    LocalDate exOut = p.getCustomer().getCheckOut();
                    // Overlaps if NOT (newOut <= exIn OR newIn >= exOut)
                    return !(newOut.compareTo(exIn) <= 0 || newIn.compareTo(exOut) >= 0);
                });
    }

    /**
     * Returns rich-format room strings for rooms with no booking conflict on [newIn, newOut).
     * Format: "Room 101 | Deluxe | ₹4000 | TV, Free WiFi"
     */
    public List<String> getAvailableRoomsForDates(LocalDate newIn, LocalDate newOut) {
        return roomService.getRoomMap().values().stream()
                .filter(r -> isRoomAvailableForDates(r, newIn, newOut))
                .sorted(Comparator.comparing(AbstractRoom::getRoomNumber))
                .map(r -> "Room " + r.getRoomNumber() + " | " + r.getType()
                        + " | ₹" + String.format("%.0f", r.calculateFinalPrice())
                        + " | " + r.getProvidedAmenities())
                .collect(Collectors.toList());
    }

    /**
     * Extracts the bare room number from either format:
     *  - Legacy:  "101 - Deluxe - Rs 4000"
     *  - New:     "Room 101 | Deluxe | ₹4000 | WiFi"
     */
    private String extractRoomNo(String roomSelection) {
        if (roomSelection == null) return "";
        if (roomSelection.startsWith("Room ")) {
            return roomSelection.split(" ")[1];
        }
        return roomSelection.split(" - ")[0];
    }
}
