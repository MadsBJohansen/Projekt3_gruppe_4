package com.gruppe4.projekt3_gruppe_4.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CarStatusChange {
    private final LocalDateTime changedAt;
    private final String status;

    // Ansvarlig: Aleni Agami
    public CarStatusChange(LocalDateTime changedAt, String status) {
        this.changedAt = changedAt;
        this.status = status;
    }

    // Ansvarlige: Aleni Agami, Gustav Clement
    public LocalDateTime changedAt() {
        return changedAt;
    }

    // Ansvarlig: Mads Johansen
    public String getFormattedChangedAt() {
        return changedAt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
    }

    // Ansvarlig: Aleni Agami
    public String getStatus() {
        return status;
    }
}
