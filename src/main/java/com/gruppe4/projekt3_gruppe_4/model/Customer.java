package com.gruppe4.projekt3_gruppe_4.model;

public class Customer {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String streetAddress;
    private int zipCodeId;

    // Ansvarlig: MJ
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

    // Ansvarlig: MJ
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

    // Ansvarlig: MJ
    public Customer(){}

    // Ansvarlig: MJ
    public int getId() {
        return id;
    }

    // Ansvarlig: MJ
    public String getFirstName() {
        return firstName;
    }

    // Ansvarlig: MJ
    public String getLastName() {
        return lastName;
    }

    // Ansvarlig: MJ
    public String getEmail() {
        return email;
    }

    // Ansvarlig: MJ
    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Ansvarlig: MJ
    public String getStreetAddress() {
        return streetAddress;
    }

    // Ansvarlig: MJ
    public int getZipCodeId() {
        return zipCodeId;
    }

    // Ansvarlig: MJ
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: MJ
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    // Ansvarlig: MJ
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    // Ansvarlig: MJ
    public void setEmail(String email) {
        this.email = email;
    }

    // Ansvarlig: MJ
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    // Ansvarlig: MJ
    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    // Ansvarlig: MJ
    public void setZipCodeId(int zipCodeId) {
        this.zipCodeId = zipCodeId;
    }
}
