package com.carrental.factory;

import com.carrental.model.Vehicle;
import com.carrental.model.Sedan;
import com.carrental.model.SUV;
import com.carrental.model.ElectricCar;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Factory creating {@link Vehicle} instances with category-based default daily rates.
 */
public class VehicleFactory {

    public Vehicle createVehicle(
            String id,
            String licensePlate,
            String brand,
            String model,
            int year,
            VehicleType type) {
        Objects.requireNonNull(type, "type boş olamaz");
        BigDecimal defaultRate = switch (type) {
            case ECONOMY -> new BigDecimal("900.00");
            case SEDAN -> new BigDecimal("1300.00");
            case SUV -> new BigDecimal("1950.00");
            case ELECTRIC_CAR -> throw new IllegalArgumentException("Elektrikli araç için günlük ücret belirtin");
        };
        return createVehicleWithRate(id, licensePlate, brand, model, year, type, defaultRate);
    }

    public Vehicle createVehicleWithRate(
            String id,
            String licensePlate,
            String brand,
            String model,
            int year,
            VehicleType type,
            BigDecimal dailyRate) {
        Objects.requireNonNull(type, "type boş olamaz");
        Objects.requireNonNull(dailyRate, "dailyRate boş olamaz");
        if (dailyRate.signum() <= 0) {
            throw new IllegalArgumentException("Günlük ücret pozitif olmalıdır");
        }
        return switch (type) {
            case ECONOMY -> new Vehicle(id, licensePlate, brand, model, year, dailyRate, true);
            case SEDAN -> new Sedan(id, licensePlate, brand, model, year, dailyRate, true);
            case SUV -> new SUV(id, licensePlate, brand, model, year, dailyRate, true);
            case ELECTRIC_CAR -> new ElectricCar(id, licensePlate, brand, model, year, dailyRate, true);
        };
    }
}
