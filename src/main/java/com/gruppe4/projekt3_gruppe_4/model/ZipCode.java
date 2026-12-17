package com.gruppe4.projekt3_gruppe_4.model;

public class ZipCode {
    private int id;
    private String zipCode;
    private String city;

    // Ansvarlig: Mads Johansen
    public ZipCode(int id, String zipCode, String city) {
        this.id = id;
        this.zipCode = zipCode;
        this.city = city;

    }

    // Ansvarlig: Mads Johansen
    public int getZipCodeId() {
        return id;
    }

    // Ansvarlig: Mads Johansen
    public String getZipCode() {
        return zipCode;
    }

    // Ansvarlig: Mads Johansen
    public String getCity() {
        return city;
    }

    // Ansvarlig: Mads Johansen
    public void setZipCodeId(int zipCodeId) {
        this.id = zipCodeId;
    }

    // Ansvarlig: Mads Johansen
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    // Ansvarlig: Mads Johansen
    public void setCity(String city) {
        this.city = city;
    }
}