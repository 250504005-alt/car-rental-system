package com.carrental.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Charges six days for each full week and the daily rate for remaining days. */
public class WeeklyPricingStrategy extends DailyPricingStrategy {

    /** Returns the name used to identify this pricing strategy. */
    @Override
    public String getName() {
        return "WEEKLY";
    }

    /** Calculates the price from the daily rate and the rental duration. */
    @Override
    public BigDecimal calculatePrice(BigDecimal dailyRate, long days) {
        validateInputs(dailyRate, days);
        long billableDays = days - days / 7;
        return dailyRate.multiply(BigDecimal.valueOf(billableDays))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
