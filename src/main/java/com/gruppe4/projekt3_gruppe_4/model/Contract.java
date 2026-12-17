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

    // Ansvarlige: Rasmus Gøtze, Aleni Agami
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

    // Ansvarlig: Rasmus Gøtze
    public Contract() {
    }

    // Ansvarlig: Rasmus Gøtze
    public LocalDate getContractEndDate() {
        return startDate.plusMonths(period);
    }

    // Active = started, not canceled and not returned.
    // Ansvarlige: Gustav Clement, Mads Johansen
    public boolean isActive() {
        LocalDate today = LocalDate.now();
        return !startDate.isAfter(today)
                && canceledAt == null
                && carReturnDate == null;
    }

    // Ansvarlig: Rasmus Gøtze
    public int getId() {
        return id;
    }

    // Ansvarlig: Rasmus Gøtze
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: Rasmus Gøtze
    public int getCustomerId() {
        return customerId;
    }

    // Ansvarlig: Rasmus Gøtze
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    // Ansvarlig: Rasmus Gøtze
    public int getCarId() {
        return carId;
    }

    // Ansvarlig: Rasmus Gøtze
    public void setCarId(int carId) {
        this.carId = carId;
    }

    // Ansvarlig: Rasmus Gøtze
    public int getLocationId() {
        return locationId;
    }

    // Ansvarlig: Rasmus Gøtze
    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    // Ansvarlig: Rasmus Gøtze
    public int getUserId() {
        return userId;
    }

    // Ansvarlig: Mads Johansen
    public int getRentedWithinMonths(){
        return rentedWithinMonths;
    }

    // Ansvarlig: Rasmus Gøtze
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Ansvarlig: Rasmus Gøtze
    public LocalDate getStartDate() {
        return startDate;
    }

    // Ansvarlig: Rasmus Gøtze
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    // Ansvarlig: Rasmus Gøtze
    public LocalDate getCarReturnDate() {
        return carReturnDate;
    }


    // Ansvarlig: Aleni Agami
    public Integer getReturnMileage() {
        return returnMileage;
    }


    // Ansvarlig: Rasmus Gøtze
    public LocalDateTime getCanceledAt() {
        return canceledAt;
    }


    // Ansvarlig: Rasmus Gøtze
    public int getPeriod() {
        return period;
    }

    // Ansvarlig: Rasmus Gøtze
    public void setPeriod(int period) {
        this.period = period;
    }

    // Ansvarlig: Rasmus Gøtze
    public BigDecimal getMonthlyPrice() {
        return monthlyPrice;
    }

    // Ansvarlig: Rasmus Gøtze
    public void setMonthlyPrice(BigDecimal monthlyPrice) {
        this.monthlyPrice = monthlyPrice;
    }

    // The status is not saved in the database. It is calculated from the dates.
    // The order of the checks matters, fx a canceled contract is always "Canceled".
    // Ansvarlig: Gustav Clement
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
