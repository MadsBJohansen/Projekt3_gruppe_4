package com.gruppe4.projekt3_gruppe_4.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Contract {

private int id;
private int customerId;
private int carId;
private int locationId;
private int userId;
private LocalDate startDate;
private LocalDate carReturnDate;
private Integer returnMileage;
private LocalDateTime canceledAt;
private int period;
private BigDecimal monthlyPrice;
// The car gets the status RENTED when the contract starts within this many months.
private int rentedWithinMonths = 4;

    // Ansvarlige: RG, AA
    public Contract(int id, int customerId, int carId, int locationId, int userId, LocalDate startDate,
                LocalDate carReturnDate, Integer returnMileage, LocalDateTime canceledAt, int period, BigDecimal monthlyPrice) {
    this.id = id;
    this.customerId = customerId;
    this.carId = carId;
    this.locationId = locationId;
    this.userId = userId;
    this.startDate = startDate;
    this.carReturnDate = carReturnDate;
    this.returnMileage = returnMileage;
    this.canceledAt = canceledAt;
    this.period = period;
    this.monthlyPrice = monthlyPrice;
    }

    // Ansvarlig: RG
    public Contract() {
    }

    // Ansvarlig: RG
    public LocalDate getContractEndDate() {
        return startDate.plusMonths(period);
    }

    // Active = started, not canceled and not returned.
    // Ansvarlige: GC, MJ
    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !startDate.isAfter(today)
                && canceledAt == null
                && carReturnDate == null;
    }

    // Ansvarlig: RG
    public int getId() {
        return id;
    }

    // Ansvarlig: RG
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: RG
    public int getCustomerId() {
        return customerId;
    }

    // Ansvarlig: RG
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    // Ansvarlig: RG
    public int getCarId() {
        return carId;
    }

    // Ansvarlig: RG
    public void setCarId(int carId) {
        this.carId = carId;
    }

    // Ansvarlig: RG
    public int getLocationId() {
        return locationId;
    }

    // Ansvarlig: RG
    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    // Ansvarlig: RG
    public int getUserId() {
        return userId;
    }

    // Ansvarlig: MJ
    public int getRentedWithinMonths(){
        return rentedWithinMonths;
    }

    // Ansvarlig: RG
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Ansvarlig: RG
    public LocalDate getStartDate() {
        return startDate;
    }

    // Ansvarlig: RG
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    // Ansvarlig: RG
    public LocalDate getCarReturnDate() {
        return carReturnDate;
    }


    // Ansvarlig: AA
    public Integer getReturnMileage() {
        return returnMileage;
    }


    // Ansvarlig: RG
    public LocalDateTime getCanceledAt() {
        return canceledAt;
    }


    // Ansvarlig: RG
    public int getPeriod() {
        return period;
    }

    // Ansvarlig: RG
    public void setPeriod(int period) {
        this.period = period;
    }

    // Ansvarlig: RG
    public BigDecimal getMonthlyPrice() {
        return monthlyPrice;
    }

    // Ansvarlig: RG
    public void setMonthlyPrice(BigDecimal monthlyPrice) {
        this.monthlyPrice = monthlyPrice;
    }

    // The status is not saved in the database. It is calculated from the dates.
    // The order of the checks matters, fx a canceled contract is always "Canceled".
    // Ansvarlig: GC
    public String getStatus() {
        if (canceledAt != null) {
            return "Canceled";
        }
        if (carReturnDate != null) {
            return "Completed";
        }
        if (startDate.isAfter(LocalDate.now())) {
            return "Upcoming";
        }
        return "Active";
    }

}
