package com.hotel.app.controllers;

import com.hotel.app.MainApp;
import com.hotel.app.fx.RoomFX;
import com.hotel.app.fx.UserFX;
import com.hotel.app.models.AbstractRoom;
import com.hotel.app.models.BookingPair;
import com.hotel.app.models.Customer;
import com.hotel.app.models.DeluxeRoom;
import com.hotel.app.models.RoomType;
import com.hotel.app.models.StandardRoom;
import com.hotel.app.models.SystemLog;
import com.hotel.app.models.SystemUser;
import com.hotel.app.services.BookingService;
import com.hotel.app.services.DataManager;
import com.hotel.app.services.LogService;
import com.hotel.app.services.RevenueService;
import com.hotel.app.services.RoomService;
import com.hotel.app.services.UserService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OwnerDashboardController {
    
    private MainApp mainApp;
    private RoomService roomService;
    private BookingService bookingService;
    private UserService userService;

    public OwnerDashboardController(MainApp mainApp, RoomService roomService,
                                    BookingService bookingService, UserService userService) {
        this.mainApp = mainApp;
        this.roomService = roomService;
        this.bookingService = bookingService;
        this.userService = userService;
    }
    
    public RoomService getRoomService()   { return roomService; }
    public BookingService getBookingService() { return bookingService; }
    public UserService getUserService()   { return userService; }
    
    public String getCurrentlyLoggedInUser() {
        return mainApp.getCurrentlyLoggedInUser();
    }
    
    public void logout(javafx.stage.Stage stage) {
        mainApp.showLoginScreen(stage);
    }
    
    // -----------------------------------------------------------------------
    // EXISTING FEATURES (unchanged)
    // -----------------------------------------------------------------------

    public void sortRoomsByPrice() {
        List<AbstractRoom> sortedList = new ArrayList<>(roomService.getRoomMap().values());
        sortedList.sort(Comparator.comparing(AbstractRoom::getPrice));
        roomService.getRoomObservableList().clear();
        for (AbstractRoom r : sortedList) {
            roomService.getRoomObservableList().add(new RoomFX(r));
        }
    }
    
    public void saveState() {
        DataManager.saveData(
            new ArrayList<>(roomService.getRoomMap().values()),
            bookingService.getActiveBookings(),
            userService.getUserDatabase()
        );
    }
    
    public String addStaff(String user, String pass, String name, String contact, String email, SystemUser.Role role) {
        if (user.isEmpty() || pass.isEmpty() || name.isEmpty() || contact.isEmpty() || email.isEmpty() || role == null) {
            return "All fields are mandatory.";
        }
        if (userService.getUserDatabase().containsKey(user)) {
            return "Username already exists!";
        }
        userService.addUser(new SystemUser(user, pass, role, name, contact, email));
        LogService.getInstance().log(getCurrentlyLoggedInUser(), "Created Staff Account: " + user + " (" + role + ")");
        return null; // success
    }
    
    public String revokeStaff(UserFX selected) {
        if (selected == null) {
            return "Please select a user to revoke.";
        }
        if (selected.getUsername().equals(mainApp.getCurrentlyLoggedInUser())) {
            return "You cannot delete the account you are currently logged into.";
        }
        userService.getUserDatabase().remove(selected.getUsername());
        userService.getUserObservableList().remove(selected);
        LogService.getInstance().log(getCurrentlyLoggedInUser(), "Revoked Account: " + selected.getUsername());
        return null; // success
    }
    
    public String toggleMaintenance(String rNo) {
        if (rNo == null) return "Please select a room first.";
        AbstractRoom room = roomService.getRoomMap().get(rNo);
        if (!room.isAvailable() && !room.isUnderService()) {
            return "Cannot put an occupied room under service!";
        }
        room.setUnderService(!room.isUnderService());
        roomService.refreshRoomList();
        String status = room.isUnderService() ? "Under Maintenance" : "Available";
        LogService.getInstance().log(getCurrentlyLoggedInUser(), "Room " + rNo + " set to " + status);
        return null; // Success
    }
    
    public AbstractRoom getRoom(String rNo) {
        return roomService.getRoomMap().get(rNo);
    }
    
    public String addRoom(String rNo, String priceStr, RoomType type, boolean wifi, boolean breakfast) {
        try {
            double price = Double.parseDouble(priceStr);
            if (rNo.isEmpty() || type == null) return "Empty fields";
            if (roomService.getRoomMap().containsKey(rNo)) return "Duplicate Room!";
            
            AbstractRoom newRoom = (type == RoomType.DELUXE)
                ? new DeluxeRoom(rNo, type, price, wifi, breakfast, true)
                : new StandardRoom(rNo, type, price, wifi, breakfast);
                
            roomService.addRoom(newRoom);
            LogService.getInstance().log(getCurrentlyLoggedInUser(), "Added Room " + rNo + " (" + type + ", Rs " + price + ")");
            return null; // success
        } catch (Exception ex) {
            return "Check inputs/price number.";
        }
    }

    // -----------------------------------------------------------------------
    // NEW: ANALYTICS HELPER METHODS
    // -----------------------------------------------------------------------

    /** Bookings where checkIn date == today. */
    public List<BookingPair<Customer, AbstractRoom>> getTodayBookings() {
        LocalDate today = LocalDate.now();
        return bookingService.getActiveBookings().stream()
                .filter(p -> today.equals(p.getCustomer().getCheckIn()))
                .toList();
    }

    /** Up to {@code limit} most-recent logs from LogService. */
    public List<SystemLog> getRecentLogs(int limit) {
        return LogService.getInstance().getRecentLogs(limit);
    }

    /** All logs (for the Logs page), filtered by keyword. */
    public List<SystemLog> getFilteredLogs(String keyword) {
        return LogService.getInstance().getFilteredLogs(keyword);
    }

    /**
     * Today's revenue = sum of finalBill for all checkouts processed today.
     * Source: RevenueService (checkout-only, never booking-time).
     */
    public double calculateTodayRevenue() {
        return RevenueService.getInstance().getTodayRevenue();
    }

    /**
     * Total revenue = sum of finalBill across ALL completed checkouts.
     * Source: RevenueService (checkout-only).
     */
    public double calculateTotalRevenue() {
        return RevenueService.getInstance().getTotalRevenue();
    }

    /** Occupancy rate as percentage (0-100), based on active bookings vs total rooms. */
    public double getOccupancyRate() {
        int total = roomService.getRoomMap().size();
        if (total == 0) return 0;
        long occupied = roomService.getRoomMap().values().stream()
                .filter(r -> !r.isAvailable() && !r.isUnderService()).count();
        return (occupied * 100.0) / total;
    }

    /**
     * Room that has generated the highest cumulative checkout revenue.
     * Source: RevenueService — groups completed checkouts by room number.
     */
    public String getHighestRevenueRoom() {
        return RevenueService.getInstance().getHighestRevenueRoom();
    }

    /** All active bookings (for dashboard analytics). */
    public List<BookingPair<Customer, AbstractRoom>> getAllBookings() {
        return bookingService.getActiveBookings();
    }

    /**
     * Validates staff input for email format and phone length.
     * Returns null on success or an error message.
     */
    public String validateStaffInput(String user, String pass, String name,
                                     String contact, String email, SystemUser.Role role) {
        if (user.isBlank() || pass.isBlank() || name.isBlank()
                || contact.isBlank() || email.isBlank() || role == null) {
            return "All fields are mandatory.";
        }
        if (!contact.matches("\\d{10}")) {
            return "Contact must be exactly 10 digits.";
        }
        if (!email.matches("^[\\w.%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            return "Enter a valid email address.";
        }
        if (userService.getUserDatabase().containsKey(user)) {
            return "Username already exists!";
        }
        return null;
    }

    /**
     * Exports all current logs to a plain-text formatted string suitable for saving.
     */
    public String exportLogsAsText() {
        StringBuilder sb = new StringBuilder();
        sb.append("HOTEL MANAGEMENT SYSTEM — ACTIVITY LOG EXPORT\n");
        sb.append("Generated: ").append(java.time.LocalDateTime.now()).append("\n");
        sb.append("=".repeat(60)).append("\n");
        for (SystemLog log : LogService.getInstance().getAllLogs()) {
            sb.append(String.format("%-20s | %-40s | %s%n",
                    log.getUsername(), log.getAction(), log.getFormattedTime()));
        }
        sb.append("=".repeat(60)).append("\n");
        sb.append("Total entries: ").append(LogService.getInstance().getAllLogs().size()).append("\n");
        return sb.toString();
    }
}
