package com.hotel.app.fx;

import com.hotel.app.models.SystemUser;
import javafx.beans.property.SimpleStringProperty;

public class UserFX {
    private SimpleStringProperty username, role, fullName, contact, email;
    
    public UserFX(SystemUser u) {
        username = new SimpleStringProperty(u.getUsername());
        role = new SimpleStringProperty(u.getRole().name());
        fullName = new SimpleStringProperty(u.getFullName());
        contact = new SimpleStringProperty(u.getContact());
        email = new SimpleStringProperty(u.getEmail());
    }
    public String getUsername() { return username.get(); }
    public String getRole() { return role.get(); }
    public String getFullName() { return fullName.get(); }
    public String getContact() { return contact.get(); }
    public String getEmail() { return email.get(); }
}
