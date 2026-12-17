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

    // Ansvarlig: GC
    public int getId() {
        return id;
    }

    // Ansvarlig: GC
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: GC
    public String getUsername() {
        return username;
    }

    // Ansvarlig: GC
    public void setUsername(String username) {
        this.username = username;
    }

    // Ansvarlig: GC
    public String getFirstName() {
        return firstName;
    }

    // Ansvarlig: GC
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    // Ansvarlig: GC
    public String getLastName() {
        return lastName;
    }

    // Ansvarlig: GC
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    // Ansvarlig: GC
    public String getPasswordHash() {
        return passwordHash;
    }

    // Ansvarlig: GC
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    // Ansvarlig: GC
    public User(int id, String firstName, String lastName, String username, String passwordHash, Role role) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;

    }

    // Ansvarlig: GC
    public User() {

    }
    // Ansvarlig: GC
    public Role getRole() {
        return role;
    }

    // Ansvarlig: GC
    public void setRole(Role role) {
        this.role = role;
    }

    // Ansvarlig: GC
    public boolean isActive() {
        return active;
    }

    // Ansvarlig: GC
    public void setActive(boolean active) {
        this.active = active;
    }

    // Ansvarlig: GC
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
