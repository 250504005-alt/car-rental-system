package com.carrental.model;

import java.math.BigDecimal;

/** SUV vehicle. */
public class SUV extends Vehicle {
    public SUV(String id, String licensePlate, String brand, String model,
                 int year, BigDecimal dailyRate, boolean available) {
        super(id, licensePlate, brand, model, year, dailyRate, available);
    }
}