package com.carrental.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Vehicle {
    private final String id;
    private final String licensePlate;
    private final String brand;
    private final String model;
    private final int year;
    private final BigDecimal dailyRate;
    private boolean available;

    public Vehicle(
            String id,
            String licensePlate,
            String brand,
            String model,
            int year,
            BigDecimal dailyRate,
            boolean available) {

        this.id = Objects.requireNonNull(id, "id boş olamaz");
        this.licensePlate = Objects.requireNonNull(licensePlate, "licensePlate boş olamaz");
        this.brand = Objects.requireNonNull(brand, "brand boş olamaz");
        this.model = Objects.requireNonNull(model, "model boş olamaz");

        if (dailyRate == null || dailyRate.signum() < 0) {
            throw new IllegalArgumentException("Günlük ücret negatif veya boş olamaz");
        }

        this.year = year;
        this.dailyRate = dailyRate;
        this.available = available;
    }

    public String getId() {
        return id;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public int getYear() {
        return year;
    }

    public BigDecimal getDailyRate() {
        return dailyRate;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return brand + " " + model + " (" + licensePlate + ")";
    }
}

