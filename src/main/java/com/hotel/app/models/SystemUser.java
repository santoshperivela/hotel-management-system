package com.hotel.app.models;

import java.io.Serializable;

public class SystemUser implements Serializable {
    public enum Role { OWNER, STAFF }
    private String username;
    private String password;
    private Role role;
    private String fullName;
    private String contact;
    private String email;

    public SystemUser(String username, String password, Role role, String fullName, String contact, String email) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.fullName = fullName;
        this.contact = contact;
        this.email = email;
    }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public String getFullName() { return fullName; }
    public String getContact() { return contact; }
    public String getEmail() { return email; }
}
