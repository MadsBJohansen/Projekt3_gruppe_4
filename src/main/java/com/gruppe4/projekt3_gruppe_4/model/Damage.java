package com.gruppe4.projekt3_gruppe_4.model;

import java.math.BigDecimal;

public class Damage {
    private int id;
    private int damageReportId;
    private String description;
    private BigDecimal repairCost;

    // Ansvarlig: GC
    public int getId() {
        return id;
    }

    // Ansvarlig: GC
    public void setId(int id) {
        this.id = id;
    }

    // Ansvarlig: GC
    public int getDamageReportId() {
        return damageReportId;
    }

    // Ansvarlig: GC
    public void setDamageReportId(int damageReportId) {
        this.damageReportId = damageReportId;
    }

    // Ansvarlig: GC
    public String getDescription() {
        return description;
    }

    // Ansvarlig: GC
    public void setDescription(String description) {
        this.description = description;
    }

    // Ansvarlig: GC
    public BigDecimal getRepairCost() {
        return repairCost;
    }

    // Ansvarlig: GC
    public void setRepairCost(BigDecimal repairCost) {
        this.repairCost = repairCost;
    }

    // Ansvarlig: GC
    public Damage(int id, int damageReportId, String description, BigDecimal repairCost) {
        this.id = id;
        this.damageReportId = damageReportId;
        this.description = description;
        this.repairCost = repairCost;
    }

    // Ansvarlig: GC
    public Damage() {
    }
}
