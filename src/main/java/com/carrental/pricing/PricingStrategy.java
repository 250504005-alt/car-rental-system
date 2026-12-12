package com.carrental.pricing;

import com.carrental.model.Rental;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Functional strategy contract for calculating rental price for a {@link Rental}.
 */
@FunctionalInterface
public interface PricingStrategy {

    BigDecimal calculate(Rental rental);

    default String getName() {
        return getClass().getSimpleName();
    }

    default BigDecimal calculatePrice(BigDecimal dailyRate, long days) {
        Objects.requireNonNull(dailyRate, "dailyRate must not be null");
        if (dailyRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("dailyRate must not be negative");
        }
        if (days <= 0) {
            throw new IllegalArgumentException("days must be positive");
        }
        return dailyRate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }
}
