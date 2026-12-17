package com.carrental.model;

import java.math.BigDecimal;

/** Sedan vehicle. */
public class Sedan extends Vehicle {
    public Sedan(String id, String licensePlate, String brand, String model,
                 int year, BigDecimal dailyRate, boolean available) {
        super(id, licensePlate, brand, model, year, dailyRate, available);
    }
}