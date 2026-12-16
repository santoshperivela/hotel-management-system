package com.hotel.app;

import com.hotel.app.controllers.LoginController;
import com.hotel.app.controllers.OwnerDashboardController;
import com.hotel.app.controllers.StaffDashboardController;
import com.hotel.app.models.*;
import com.hotel.app.services.BookingService;
import com.hotel.app.services.DataManager;
import com.hotel.app.services.RoomService;
import com.hotel.app.services.UserService;
import com.hotel.app.ui.LoginUI;
import com.hotel.app.ui.OwnerDashboardUI;
import com.hotel.app.ui.StaffDashboardUI;

import javafx.application.Application;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

public class MainApp extends Application {

    private RoomService roomService = new RoomService();
    private BookingService bookingService = new BookingService();
    private UserService userService = new UserService();
    
    private String currentlyLoggedInUser = "";
    private Stage primaryStage; // store so all screens can reuse it

    public static void main(String[] args) { 
        launch(args); 
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Grand Meridian Hotel — Management System");
        seedInitialData();
        showLoginScreen(primaryStage);
    }

    @SuppressWarnings("unchecked")
    private void seedInitialData() {
        Object[] loadedData = DataManager.loadData();
        
        if (loadedData != null) {
            System.out.println("Loading saved state...");
            List<AbstractRoom> savedRooms = (List<AbstractRoom>) loadedData[0];
            List<BookingPair<Customer, AbstractRoom>> savedBookings = (List<BookingPair<Customer, AbstractRoom>>) loadedData[1];
            Map<String, SystemUser> savedUsers = (Map<String, SystemUser>) loadedData[2];
            
            for (AbstractRoom room : savedRooms) roomService.addRoom(room);
            for (BookingPair<Customer, AbstractRoom> pair : savedBookings) {
                bookingService.addBooking(pair);
            }
            if (savedUsers != null && !savedUsers.isEmpty()) {
                for (SystemUser user : savedUsers.values()) userService.addUser(user);
            }
        } 
        
        if (roomService.getRoomMap().isEmpty()) {
            System.out.println("Loading default rooms...");
            roomService.addRoom(new StandardRoom("101", RoomType.SINGLE, 1500, true, false));
            roomService.addRoom(new StandardRoom("102", RoomType.DOUBLE, 2500, true, true));
            roomService.addRoom(new DeluxeRoom("201", RoomType.DELUXE, 4000, true, true, true));
            roomService.addRoom(new StandardRoom("103", RoomType.SINGLE, 1500, true, false));
            roomService.addRoom(new StandardRoom("104", RoomType.DOUBLE, 2600, true, true));
            roomService.addRoom(new DeluxeRoom("202", RoomType.DELUXE, 4500, true, true, true));
            roomService.addRoom(new DeluxeRoom("203", RoomType.DELUXE, 4200, true, true, false));
        }

        if (userService.getUserDatabase().isEmpty()) {
            // Never commit working credentials to source control. Configure these
            // values in the environment before the first launch.
            addConfiguredUser("HOTEL_OWNER_USERNAME", "owner", "HOTEL_OWNER_PASSWORD",
                    SystemUser.Role.OWNER, "Hotel Owner");
            addConfiguredUser("HOTEL_STAFF_USERNAME", "staff", "HOTEL_STAFF_PASSWORD",
                    SystemUser.Role.STAFF, "Hotel Staff");
            if (userService.getUserDatabase().isEmpty()) {
                System.err.println("No login accounts configured. Set HOTEL_OWNER_PASSWORD "
                        + "before starting the application.");
            }
        }
    }

    private void addConfiguredUser(String usernameVariable, String defaultUsername,
                                   String passwordVariable, SystemUser.Role role, String fullName) {
        String password = System.getenv(passwordVariable);
        if (password == null || password.isBlank()) {
            return;
        }
        String username = System.getenv().getOrDefault(usernameVariable, defaultUsername);
        userService.addUser(new SystemUser(username, password, role, fullName, "", ""));
    }
    
    public void setCurrentlyLoggedInUser(String username) {
        this.currentlyLoggedInUser = username;
    }
    
    public String getCurrentlyLoggedInUser() {
        return currentlyLoggedInUser;
    }

    public void showLoginScreen(Stage stage) {
        setCurrentlyLoggedInUser(""); 
        Stage target = (stage != null) ? stage : this.primaryStage;
        LoginController controller = new LoginController(this, userService);
        LoginUI ui = new LoginUI(controller);
        ui.show(target);
    }
    
    public void showOwnerDashboard(Stage stage) {
        Stage target = (stage != null) ? stage : this.primaryStage;
        OwnerDashboardController controller = new OwnerDashboardController(this, roomService, bookingService, userService);
        OwnerDashboardUI ui = new OwnerDashboardUI(controller);
        ui.show(target);
    }
    
    public void showStaffDashboard(Stage stage) {
        Stage target = (stage != null) ? stage : this.primaryStage;
        StaffDashboardController controller = new StaffDashboardController(this, roomService, bookingService);
        StaffDashboardUI ui = new StaffDashboardUI(controller);
        ui.show(target);
    }
}
