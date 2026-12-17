package com.gruppe4.projekt3_gruppe_4.model;

import java.math.BigDecimal;

public class Car {
    private int id;
    private String vin;
    private String trimLevel;
    private int mileage;
    private BigDecimal basePrice;
    private BigDecimal co2Emission;
    private String licensePlate;
    private int currentLocationId;
    private String brand;
    private String model;
    private int year;
    private String status;

    // Ansvarlige: Mads Johansen, Aleni Agami
    public Car() {
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public Car(String vin, String trimLevel, int mileage,
               BigDecimal basePrice, BigDecimal co2Emission,
               String licensePlate, int currentLocationId,
               String brand, String model, int year) {
        this.vin = vin;
        this.trimLevel = trimLevel;
        this.mileage = mileage;
        this.basePrice = basePrice;
        this.co2Emission = co2Emission;
        this.licensePlate = licensePlate;
        this.currentLocationId = currentLocationId;
        this.brand = brand;
        this.model = model;
        this.year = year;
    }

    // Ansvarlige: Gustav Clement, Aleni Agami
    public Car(int id, String vin, String trimLevel, int mileage, BigDecimal basePrice, BigDecimal co2Emission,
               String licensePlate, int currentLocationId, String brand, String model, int year) {
        this.id = id;
        this.vin = vin;
        this.trimLevel = trimLevel;
        this.mileage = mileage;
        this.basePrice = basePrice;
        this.co2Emission = co2Emission;
        this.licensePlate = licensePlate;
        this.currentLocationId = currentLocationId;
        this.brand = brand;
        this.model = model;
        this.year = year;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public int getId() {
        return id;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public String getVin() {
        return vin;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public String getTrimLevel() {
        return trimLevel;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public int getMileage() {
        return mileage;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public BigDecimal getBasePrice() {
        return basePrice;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public BigDecimal getCo2Emission() {
        return co2Emission;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public String getLicensePlate() {
        return licensePlate;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public int getCurrentLocationId() {
        return currentLocationId;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public String getBrand() {
        return brand;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public String getModel() {
        return model;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public int getYear() {
        return year;
    }

    // Ansvarlig: Aleni Agami
    public String getStatus() {
        return status;
    }

    // Ansvarlig: Aleni Agami
    public void setStatus(String status) {
        this.status = status;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setVin(String vin) {
        this.vin = vin;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setTrimLevel(String trimLevel) {
        this.trimLevel = trimLevel;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setMileage(int mileage) {
        this.mileage = mileage;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setCo2Emission(BigDecimal co2Emission) {
        this.co2Emission = co2Emission;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setCurrentLocationId(int currentLocationId) {
        this.currentLocationId = currentLocationId;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setBrand(String brand) {
        this.brand = brand;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setYear(int year) {
        this.year = year;
    }

    // Ansvarlige: Mads Johansen, Aleni Agami
    public void setModel(String model) {
        this.model = model;
    }

    // Ansvarlig: Rasmus Gøtze
    @Override
    public String toString() {
        return super.toString();
    }
}