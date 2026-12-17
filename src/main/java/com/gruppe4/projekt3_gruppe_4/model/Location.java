package com.gruppe4.projekt3_gruppe_4.model;

public class Location {

    private int id;
    private String name;
    private String streetAddress;
    private int zipCodeId;

    // Ansvarlige: Aleni Agami, Mads Johansen
    public Location(int id, String name, String streetAddress, int zipCodeId) {
        this.id = id;
        this.name = name;
        this.streetAddress = streetAddress;
        this.zipCodeId = zipCodeId;
    }

    // Ansvarlig: Mads Johansen
    public String getStreetAddress() {
        return streetAddress;
    }

    // Ansvarlige: Aleni Agami, Mads Johansen
    public int getZipCodeId() {
        return zipCodeId;
    }

    // Ansvarlig: Aleni Agami
    public int getId() {
        return id;
    }

    // Ansvarlig: Aleni Agami
    public String getName() {
        return name;
    }

    // Ansvarlig: Mads Johansen
    public void setId(int id) {

        this.id = id;
    }

    // Ansvarlig: Mads Johansen
    public void setName(String name) {
        this.name = name;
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
