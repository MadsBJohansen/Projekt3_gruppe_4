package com.gruppe4.projekt3_gruppe_4.model;

public class Customer {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String streetAddress;
    private int zipCodeId;

    // Ansvarlig: Mads Johansen
    public Customer(int id,
                    String firstName,
                    String lastName,
                    String email,
                    String phoneNumber,
                    String streetAddress,
                    int zipCodeId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.streetAddress = streetAddress;
        this.zipCodeId = zipCodeId;
    }

    // Ansvarlig: Mads Johansen
    public Customer(String firstName,
                    String lastName,
                    String email,
                    String phoneNumber,
                    String streetAddress,
                    int zipCodeId) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.streetAddress = streetAddress;
        this.zipCodeId = zipCodeId;
    }

    // Ansvarlig: Mads Johansen
    public Customer(){}

    // Ansvarlig: Mads Johansen
    public int getId() {
        return id;
    }

    // Ansvarlig: Mads Johansen
    public String getFirstName() {
        return firstName;
    }

    // Ansvarlig: Mads Johansen
    public String getLastName() {
        return lastName;
    }

    // Ansvarlig: Mads Johansen
    public String getEmail() {
        return email;
    }

    // Ansvarlig: Mads Johansen
    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Ansvarlig: Mads Johansen
    public String getStreetAddress() {
        return streetAddress;
    }

    // Ansvarlig: Mads Johansen
    public int getZipCodeId() {
        return zipCodeId;
    }

    // Ansvarlig: Mads Johansen
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: Mads Johansen
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    // Ansvarlig: Mads Johansen
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    // Ansvarlig: Mads Johansen
    public void setEmail(String email) {
        this.email = email;
    }

    // Ansvarlig: Mads Johansen
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // Ansvarlig: Mads Johansen
    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    // Ansvarlig: Mads Johansen
    public void setZipCodeId(int zipCodeId) {
        this.zipCodeId = zipCodeId;
    }
}
