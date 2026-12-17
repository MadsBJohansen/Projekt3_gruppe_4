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

    public Contract() {
    }

    public LocalDate getContractEndDate() {
        return startDate.plusMonths(period);
    }

    // Active = started, not past the end date, not canceled and not returned.
    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !startDate.isAfter(today)
                && getContractEndDate().isAfter(today)
                && canceledAt == null
                && carReturnDate == null;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getCarId() {
        return carId;
    }

    public void setCarId(int carId) {
        this.carId = carId;
    }

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    public int getUserId() {
        return userId;
    }

    public int getRentedWithinMonths(){
        return rentedWithinMonths;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getCarReturnDate() {
        return carReturnDate;
    }

    public void setCarReturnDate(LocalDate carReturnDate) {
        this.carReturnDate = carReturnDate;
    }

    public Integer getReturnMileage() {
        return returnMileage;
    }

    public void setReturnMileage(Integer returnMileage) {
        this.returnMileage = returnMileage;
    }

    public LocalDateTime getCanceledAt() {
        return canceledAt;
    }

    public void setCanceledAt(LocalDateTime canceledAt) {
        this.canceledAt = canceledAt;
    }

    public int getPeriod() {
        return period;
    }

    public void setPeriod(int period) {
        this.period = period;
    }

    public BigDecimal getMonthlyPrice() {
        return monthlyPrice;
    }

    public void setMonthlyPrice(BigDecimal monthlyPrice) {
        this.monthlyPrice = monthlyPrice;
    }

    // The status is not saved in the database. It is calculated from the dates.
    // The order of the checks matters, fx a canceled contract is always "Canceled".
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

    public void setRentedWithinMonths(int rentedWithinMonths){
        this.rentedWithinMonths = rentedWithinMonths;
    }
}
