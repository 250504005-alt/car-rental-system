package com.carrental.pricing;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class PricingStrategyTest {

    @Test
    void dailyPricingCalculatesStandardTotal() {
        PricingStrategy strategy = new DailyPricingStrategy();
        BigDecimal total = strategy.calculatePrice(new BigDecimal("1250.00"), 3);
        assertEquals(new BigDecimal("3750.00"), total);
    }

    @Test
    void longTermDiscountAppliesWhenThresholdMet() {
        PricingStrategy strategy = new LongTermDiscountPricingStrategy(7, new BigDecimal("0.15"));
        assertEquals(new BigDecimal("5000.00"), strategy.calculatePrice(new BigDecimal("1000.00"), 5));
        assertEquals(new BigDecimal("5950.00"), strategy.calculatePrice(new BigDecimal("1000.00"), 7));
    }

    @Test
    void invalidInputsThrowIllegalArgumentException() {
        PricingStrategy strategy = new DailyPricingStrategy();
        assertThrows(IllegalArgumentException.class, () -> strategy.calculatePrice(new BigDecimal("1000.00"), 0));
        assertThrows(IllegalArgumentException.class, () -> strategy.calculatePrice(new BigDecimal("-10.00"), 2));
    }
}
