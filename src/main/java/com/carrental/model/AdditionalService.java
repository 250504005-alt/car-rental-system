package com.carrental.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Optional add-ons a customer can select during reservation (FR-03).
 * Each add-on is charged per rental day.
 */
public enum AdditionalService {
    INSURANCE("Sigorta", new BigDecimal("150.00")),
    GPS("GPS", new BigDecimal("50.00")),
    CHILD_SEAT("Çocuk koltuğu", new BigDecimal("40.00"));

    private final String displayName;
    private final BigDecimal dailyFee;

    AdditionalService(String displayName, BigDecimal dailyFee) {
        this.displayName = displayName;
        this.dailyFee = dailyFee;
    }

    /**
     * Returns the human-readable name of the add-on.
     *
     * @return display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the fee charged for each rental day.
     *
     * @return daily fee
     */
    public BigDecimal getDailyFee() {
        return dailyFee;
    }

    /**
     * Calculates the total fee of this add-on for the given number of days.
     *
     * @param days number of rental days, must be positive
     * @return fee rounded to 2 decimal places
     * @throws IllegalArgumentException if days is not positive
     */
    public BigDecimal calculateFee(long days) {
        if (days <= 0) {
            throw new IllegalArgumentException("days must be positive");
        }
        return dailyFee.multiply(BigDecimal.valueOf(days))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
