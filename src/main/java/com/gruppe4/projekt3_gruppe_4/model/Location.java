package com.gruppe4.projekt3_gruppe_4.model;

public class Location {

    private int id;
    private String name;
    private String streetAddress;
    private int zipCodeId;

    // Ansvarlige: AA, MJ
    public Location(int id, String name, String streetAddress, int zipCodeId) {
        this.id = id;
        this.name = name;
        this.streetAddress = streetAddress;
        this.zipCodeId = zipCodeId;
    }

    // Ansvarlig: MJ
    public String getStreetAddress() {
        return streetAddress;
    }

    // Ansvarlige: AA, MJ
    public int getZipCodeId() {
        return zipCodeId;
    }

    // Ansvarlig: AA
    public int getId() {
        return id;
    }

    // Ansvarlig: AA
    public String getName() {
        return name;
    }

    // Ansvarlig: MJ
    public void setId(int id) {

        this.id = id;
    }

    // Ansvarlig: MJ
    public void setName(String name) {
        this.name = name;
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
