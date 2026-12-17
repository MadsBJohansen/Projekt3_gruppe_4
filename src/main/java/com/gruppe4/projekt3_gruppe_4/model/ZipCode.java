package com.gruppe4.projekt3_gruppe_4.model;

public class ZipCode {
    private int id;
    private String zipCode;
    private String city;

    // Ansvarlig: MJ
    public ZipCode(int id, String zipCode, String city) {
        this.id = id;
        this.zipCode = zipCode;
        this.city = city;

    }

    // Ansvarlig: MJ
    public int getZipCodeId() {
        return id;
    }

    // Ansvarlig: MJ
    public String getZipCode() {
        return zipCode;
    }

    // Ansvarlig: MJ
    public String getCity() {
        return city;
    }

    // Ansvarlig: MJ
    public void setZipCodeId(int zipCodeId) {
        this.id = zipCodeId;
    }

    // Ansvarlig: MJ
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    // Ansvarlig: MJ
    public void setCity(String city) {
        this.city = city;
    }
}