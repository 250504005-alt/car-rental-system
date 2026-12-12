package com.carrental.pricing;

import com.carrental.model.Rental;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Applies a percentage discount when rental duration meets or exceeds thresholdDays.
 */
public class LongTermDiscountPricingStrategy extends DailyPricingStrategy {

    private final long thresholdDays;
    private final BigDecimal discountRate;

    public LongTermDiscountPricingStrategy(long thresholdDays, BigDecimal discountRate) {
        if (thresholdDays <= 0) {
            throw new IllegalArgumentException("thresholdDays must be positive");
        }
        if (discountRate == null || discountRate.compareTo(BigDecimal.ZERO) < 0
                || discountRate.compareTo(BigDecimal.ONE) >= 0) {
            throw new IllegalArgumentException("discountRate must be between 0 (inclusive) and 1 (exclusive)");
        }
        this.thresholdDays = thresholdDays;
        this.discountRate = discountRate;
    }

    @Override
    public String getName() {
        return "LONG_TERM_DISCOUNT";
    }

    @Override
    public BigDecimal calculate(Rental rental) {
        Objects.requireNonNull(rental, "rental must not be null");
        Objects.requireNonNull(rental.getVehicle(), "rental vehicle must not be null");
        return calculatePrice(rental.getVehicle().getDailyRate(), rental.getRentalDays());
    }

    @Override
    public BigDecimal calculatePrice(BigDecimal dailyRate, long days) {
        BigDecimal basePrice = super.calculatePrice(dailyRate, days);
        if (days >= thresholdDays) {
            BigDecimal multiplier = BigDecimal.ONE.subtract(discountRate);
            return basePrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
        }
        return basePrice;
    }
}
