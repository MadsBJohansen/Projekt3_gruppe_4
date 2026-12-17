package com.gruppe4.projekt3_gruppe_4.model;

import java.time.LocalDate;

public class DamageReport {
    private int id;
    private int contractId;
    private int userId;
    private LocalDate reportDate;
    private boolean finished;

    // Ansvarlig: GC
    public DamageReport(int id, int contractId, int userId, LocalDate reportDate, boolean finished) {
        this.id = id;
        this.contractId = contractId;
        this.userId = userId;
        this.reportDate = reportDate;
        this.finished = finished;
    }

    // Ansvarlig: GC
    public DamageReport(int contractId, int userId, LocalDate reportDate) {
        this.contractId = contractId;
        this.userId = userId;
        this.reportDate = reportDate;
    }

    // Ansvarlig: GC
    public int getId() {
        return id;
    }

    // Ansvarlig: GC
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: GC
    public int getContractId() {
        return contractId;
    }

    // Ansvarlig: GC
    public void setContractId(int contractId) {
        this.contractId = contractId;
    }

    // Ansvarlig: GC
    public int getUserId() {
        return userId;
    }

    // Ansvarlig: GC
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Ansvarlig: GC
    public LocalDate getReportDate() {
        return reportDate;
    }

    // Ansvarlig: GC
    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    // Ansvarlig: GC
    public boolean isFinished() {
        return finished;
    }

    // Ansvarlig: GC
    public void setFinished(boolean finished) {
        this.finished = finished;
    }
}
