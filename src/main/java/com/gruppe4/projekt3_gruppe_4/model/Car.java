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

    // Ansvarlige: MJ, AA
    public Car() {
    }

    // Ansvarlige: MJ, AA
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

    // Ansvarlige: GC, AA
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

    // Ansvarlige: MJ, AA
    public int getId() {
        return id;
    }

    // Ansvarlige: MJ, AA
    public String getVin() {
        return vin;
    }

    // Ansvarlige: MJ, AA
    public String getTrimLevel() {
        return trimLevel;
    }

    // Ansvarlige: MJ, AA
    public int getMileage() {
        return mileage;
    }

    // Ansvarlige: MJ, AA
    public BigDecimal getBasePrice() {
        return basePrice;
    }

    // Ansvarlige: MJ, AA
    public BigDecimal getCo2Emission() {
        return co2Emission;
    }

    // Ansvarlige: MJ, AA
    public String getLicensePlate() {
        return licensePlate;
    }

    // Ansvarlige: MJ, AA
    public int getCurrentLocationId() {
        return currentLocationId;
    }

    // Ansvarlige: MJ, AA
    public String getBrand() {
        return brand;
    }

    // Ansvarlige: MJ, AA
    public String getModel() {
        return model;
    }

    // Ansvarlige: MJ, AA
    public int getYear() {
        return year;
    }

    // Ansvarlig: AA
    public String getStatus() {
        return status;
    }

    // Ansvarlig: AA
    public void setStatus(String status) {
        this.status = status;
    }

    // Ansvarlige: MJ, AA
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlige: MJ, AA
    public void setVin(String vin) {
        this.vin = vin;
    }

    // Ansvarlige: MJ, AA
    public void setTrimLevel(String trimLevel) {
        this.trimLevel = trimLevel;
    }

    // Ansvarlige: MJ, AA
    public void setMileage(int mileage) {
        this.mileage = mileage;
    }

    // Ansvarlige: MJ, AA
    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    // Ansvarlige: MJ, AA
    public void setCo2Emission(BigDecimal co2Emission) {
        this.co2Emission = co2Emission;
    }

    // Ansvarlige: MJ, AA
    public void setCurrentLocationId(int currentLocationId) {
        this.currentLocationId = currentLocationId;
    }

    // Ansvarlige: MJ, AA
    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    // Ansvarlige: MJ, AA
    public void setBrand(String brand) {
        this.brand = brand;
    }

    // Ansvarlige: MJ, AA
    public void setYear(int year) {
        this.year = year;
    }

    // Ansvarlige: MJ, AA
    public void setModel(String model) {
        this.model = model;
    }

    // Ansvarlig: RG
    @Override
    public String toString() {
        return super.toString();
    }
}