package com.gruppe4.projekt3_gruppe_4.model;

import java.time.LocalDate;

public class DamageReport {
    private int id;
    private int contractId;
    private int userId;
    private LocalDate reportDate;
    private boolean finished;

    // Ansvarlig: Gustav Clement
    public DamageReport(int id, int contractId, int userId, LocalDate reportDate, boolean finished) {
        this.id = id;
        this.contractId = contractId;
        this.userId = userId;
        this.reportDate = reportDate;
        this.finished = finished;
    }

    // Ansvarlig: Gustav Clement
    public DamageReport(int contractId, int userId, LocalDate reportDate) {
        this.contractId = contractId;
        this.userId = userId;
        this.reportDate = reportDate;
    }

    // Ansvarlig: Gustav Clement
    public int getId() {
        return id;
    }

    // Ansvarlig: Gustav Clement
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: Gustav Clement
    public int getContractId() {
        return contractId;
    }

    // Ansvarlig: Gustav Clement
    public void setContractId(int contractId) {
        this.contractId = contractId;
    }

    // Ansvarlig: Gustav Clement
    public int getUserId() {
        return userId;
    }

    // Ansvarlig: Gustav Clement
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Ansvarlig: Gustav Clement
    public LocalDate getReportDate() {
        return reportDate;
    }

    // Ansvarlig: Gustav Clement
    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    // Ansvarlig: Gustav Clement
    public boolean isFinished() {
        return finished;
    }

    // Ansvarlig: Gustav Clement
    public void setFinished(boolean finished) {
        this.finished = finished;
    }
}
