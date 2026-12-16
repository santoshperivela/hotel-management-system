package com.hotel.app.controllers;

import com.hotel.app.MainApp;
import com.hotel.app.models.SystemUser;
import com.hotel.app.services.LogService;
import com.hotel.app.services.UserService;

import javafx.stage.Stage;

public class LoginController {
    
    private MainApp mainApp;
    private UserService userService;

    public LoginController(MainApp mainApp, UserService userService) {
        this.mainApp = mainApp;
        this.userService = userService;
    }

    /**
     * Validates credentials. Returns the authenticated user or null on failure.
     */
    public SystemUser authenticate(String username, String password) {
        SystemUser user = userService.getUserDatabase().get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    /**
     * Called by LoginUI on successful login to navigate to the correct dashboard.
     */
    public void onLoginSuccess(Stage stage, SystemUser user) {
        mainApp.setCurrentlyLoggedInUser(user.getUsername());
        LogService.getInstance().log(user.getUsername(), "Logged In as " + user.getRole());

        if (user.getRole() == SystemUser.Role.OWNER) {
            mainApp.showOwnerDashboard(stage);
        } else {
            mainApp.showStaffDashboard(stage);
        }
    }
}
