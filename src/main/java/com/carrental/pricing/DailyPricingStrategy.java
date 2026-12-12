package com.carrental.pricing;

import com.carrental.model.Rental;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Standard daily pricing strategy calculating dailyRate * rentalDays.
 */
public class DailyPricingStrategy implements PricingStrategy {

    @Override
    public String getName() {
        return "DAILY";
    }

    @Override
    public BigDecimal calculate(Rental rental) {
        Objects.requireNonNull(rental, "rental must not be null");
        Objects.requireNonNull(rental.getVehicle(), "rental vehicle must not be null");
        return calculatePrice(rental.getVehicle().getDailyRate(), rental.getRentalDays());
    }

    @Override
    public BigDecimal calculatePrice(BigDecimal dailyRate, long days) {
        validateInputs(dailyRate, days);
        return dailyRate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }

    protected void validateInputs(BigDecimal dailyRate, long days) {
        Objects.requireNonNull(dailyRate, "dailyRate must not be null");
        if (dailyRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("dailyRate must not be negative");
        }
        if (days <= 0) {
            throw new IllegalArgumentException("days must be positive");
        }
    }
}
