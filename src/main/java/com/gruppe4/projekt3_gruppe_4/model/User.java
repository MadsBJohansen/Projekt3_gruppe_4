package com.gruppe4.projekt3_gruppe_4.model;

import com.gruppe4.projekt3_gruppe_4.enums.Role;
public class User {
    private int id;
    private String firstName;
    private String lastName;
    private String username;
    private String passwordHash;
    private Role role;
    private boolean active;

    // Ansvarlig: Gustav Clement
    public int getId() {
        return id;
    }

    // Ansvarlig: Gustav Clement
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: Gustav Clement
    public String getUsername() {
        return username;
    }

    // Ansvarlig: Gustav Clement
    public void setUsername(String username) {
        this.username = username;
    }

    // Ansvarlig: Gustav Clement
    public String getFirstName() {
        return firstName;
    }

    // Ansvarlig: Gustav Clement
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    // Ansvarlig: Gustav Clement
    public String getLastName() {
        return lastName;
    }

    // Ansvarlig: Gustav Clement
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    // Ansvarlig: Gustav Clement
    public String getPasswordHash() {
        return passwordHash;
    }

    // Ansvarlig: Gustav Clement
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // Ansvarlig: Gustav Clement
    public User(int id, String firstName, String lastName, String username, String passwordHash, Role role) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;

    }

    // Ansvarlig: Gustav Clement
    public User() {

    }
    // Ansvarlig: Gustav Clement
    public Role getRole() {
        return role;
    }

    // Ansvarlig: Gustav Clement
    public void setRole(Role role) {
        this.role = role;
    }

    // Ansvarlig: Gustav Clement
    public boolean isActive() {
        return active;
    }

    // Ansvarlig: Gustav Clement
    public void setActive(boolean active) {
        this.active = active;
    }

    // Ansvarlig: Gustav Clement
    public boolean hasRole(Role... roles) {
        if (role == Role.ADMIN) {
            return true;
        }
        for (Role r : roles) {
            if (role == r) {
                return true;
            }
        }
        return false;
    }

}
