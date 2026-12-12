package com.carrental.pricing;

import com.carrental.model.Rental;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/** Adds 20 percent to rental days from June 1 through August 31. */
public class SeasonalPricingStrategy extends DailyPricingStrategy {

    private static final BigDecimal SURCHARGE_RATE = new BigDecimal("0.20");

    /** Returns the name used to identify this pricing strategy. */
    @Override
    public String getName() {
        return "SEASONAL";
    }

    /**
     * Calculates the seasonal price for the pickup-inclusive,
     * return-exclusive date range. The date-free helper remains a base quote.
     */
    @Override
    public BigDecimal calculate(Rental rental) {
        Objects.requireNonNull(rental, "rental must not be null");
        BigDecimal dailyRate = Objects.requireNonNull(
                rental.getVehicle(), "rental vehicle must not be null").getDailyRate();
        LocalDate pickup = rental.getPickupDate();
        LocalDate returnDate = rental.getReturnDate();
        long days = ChronoUnit.DAYS.between(pickup, returnDate);
        validateInputs(dailyRate, days);

        long seasonalDays = 0;
        for (int year = pickup.getYear(); year <= returnDate.getYear(); year++) {
            LocalDate seasonStart = LocalDate.of(year, Month.JUNE, 1);
            LocalDate seasonEnd = LocalDate.of(year, Month.SEPTEMBER, 1);
            LocalDate start = pickup.isAfter(seasonStart) ? pickup : seasonStart;
            LocalDate end = returnDate.isBefore(seasonEnd) ? returnDate : seasonEnd;
            if (start.isBefore(end)) {
                seasonalDays += ChronoUnit.DAYS.between(start, end);
            }
        }

        BigDecimal base = dailyRate.multiply(BigDecimal.valueOf(days));
        BigDecimal surcharge = dailyRate.multiply(BigDecimal.valueOf(seasonalDays))
                .multiply(SURCHARGE_RATE);
        return base.add(surcharge).setScale(2, RoundingMode.HALF_UP);
    }
}
