package com.carrental.model;

import java.time.LocalDate;
import java.util.UUID;

public class Reservation {

    private final String id;
    private final CarType carType;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Reservation(CarType carType, LocalDate startDate, int days) {
        if (days <= 0) throw new IllegalArgumentException("Days must be positive");
        if (startDate.isBefore(LocalDate.now())) throw new IllegalArgumentException("Start date cannot be in the past");

        this.id = UUID.randomUUID().toString();
        this.carType = carType;
        this.startDate = startDate;
        this.endDate = startDate.plusDays(days);
    }

    public String getId() {
        return id;
    }
    public CarType getCarType() {
        return carType;
    }
    public LocalDate getStartDate() {
        return startDate;
    }
    public LocalDate getEndDate() {
        return endDate;
    }
}