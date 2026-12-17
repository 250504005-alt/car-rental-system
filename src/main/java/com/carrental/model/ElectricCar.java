package com.carrental.model;

import java.math.BigDecimal;

/** ElectricCar vehicle. */
public class ElectricCar extends Vehicle {
    public ElectricCar(String id, String licensePlate, String brand, String model,
                 int year, BigDecimal dailyRate, boolean available) {
        super(id, licensePlate, brand, model, year, dailyRate, available);
    }
}