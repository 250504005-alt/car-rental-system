package com.carrental.pricing;

import com.carrental.model.Rental;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Calculates the late return fee (FR-08): each late day is charged
 * as dailyRate multiplied by a configurable multiplier.
 */
public class LateReturnFeeCalculator {

    private static final BigDecimal DEFAULT_MULTIPLIER = new BigDecimal("1.50");

    private final BigDecimal lateFeeMultiplier;

    /** Creates a calculator using the default multiplier (1.50). */
    public LateReturnFeeCalculator() {
        this(DEFAULT_MULTIPLIER);
    }

    /**
     * Creates a calculator with a custom multiplier.
     *
     * @param lateFeeMultiplier multiplier applied to the daily rate, must be positive
     * @throws IllegalArgumentException if the multiplier is null or not positive
     */
    public LateReturnFeeCalculator(BigDecimal lateFeeMultiplier) {
        if (lateFeeMultiplier == null || lateFeeMultiplier.signum() <= 0) {
            throw new IllegalArgumentException("lateFeeMultiplier must be positive");
        }
        this.lateFeeMultiplier = lateFeeMultiplier;
    }

    /**
     * Calculates the late fee for a rental.
     *
     * @param rental the rental being returned
     * @param actualReturnDate the date the vehicle was actually returned
     * @return the late fee, or 0.00 if the vehicle was returned on time or early
     */
    public BigDecimal calculate(Rental rental, LocalDate actualReturnDate) {
        Objects.requireNonNull(rental, "rental must not be null");
        Objects.requireNonNull(actualReturnDate, "actualReturnDate must not be null");

        long lateDays = ChronoUnit.DAYS.between(rental.getReturnDate(), actualReturnDate);
        if (lateDays <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return rental.getVehicle().getDailyRate()
                .multiply(BigDecimal.valueOf(lateDays))
                .multiply(lateFeeMultiplier)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
