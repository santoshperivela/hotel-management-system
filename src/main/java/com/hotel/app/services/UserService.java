package com.hotel.app.services;

import com.hotel.app.fx.UserFX;
import com.hotel.app.models.SystemUser;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.HashMap;
import java.util.Map;

public class UserService {
    private Map<String, SystemUser> userDatabase = new HashMap<>(); 
    private ObservableList<UserFX> userObservableList = FXCollections.observableArrayList(); 
    
    public Map<String, SystemUser> getUserDatabase() { return userDatabase; }
    public ObservableList<UserFX> getUserObservableList() { return userObservableList; }

    public void addUser(SystemUser user) {
        userDatabase.put(user.getUsername(), user);
        userObservableList.add(new UserFX(user));
    }

    public void removeUser(SystemUser user) {
        userDatabase.remove(user.getUsername());
        userObservableList.removeIf(fx -> fx.getUsername().equals(user.getUsername()));
    }
}
