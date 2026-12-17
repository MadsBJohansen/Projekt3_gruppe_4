package com.gruppe4.projekt3_gruppe_4.model;

import java.math.BigDecimal;

public class Damage {
    private int id;
    private int damageReportId;
    private String description;
    private BigDecimal repairCost;

    // Ansvarlig: Gustav Clement
    public int getId() {
        return id;
    }

    // Ansvarlig: Gustav Clement
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: Gustav Clement
    public int getDamageReportId() {
        return damageReportId;
    }

    // Ansvarlig: Gustav Clement
    public void setDamageReportId(int damageReportId) {
        this.damageReportId = damageReportId;
    }

    // Ansvarlig: Gustav Clement
    public String getDescription() {
        return description;
    }

    // Ansvarlig: Gustav Clement
    public void setDescription(String description) {
        this.description = description;
    }

    // Ansvarlig: Gustav Clement
    public BigDecimal getRepairCost() {
        return repairCost;
    }

    // Ansvarlig: Gustav Clement
    public void setRepairCost(BigDecimal repairCost) {
        this.repairCost = repairCost;
    }

    // Ansvarlig: Gustav Clement
    public Damage(int id, int damageReportId, String description, BigDecimal repairCost) {
        this.id = id;
        this.damageReportId = damageReportId;
        this.description = description;
        this.repairCost = repairCost;
    }

    // Ansvarlig: Gustav Clement
    public Damage() {
    }
}
