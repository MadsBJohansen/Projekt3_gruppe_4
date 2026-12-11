package com.gruppe4.projekt3_gruppe_4.model;

import java.time.LocalDateTime;

public class CarStatusChange {
    private final LocalDateTime changedAt;
    private final String status;

    public CarStatusChange(LocalDateTime changedAt, String status) {
        this.changedAt = changedAt;
        this.status = status;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public String getStatus() {
        return status;
    }
}
