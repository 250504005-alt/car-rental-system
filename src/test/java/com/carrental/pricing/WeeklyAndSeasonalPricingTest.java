package com.carrental.pricing;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.service.PricingService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WeeklyAndSeasonalPricingTest {

    @Test
    void weeklyPricingChargesSixDaysPerFullWeek() {
        PricingService pricing = new PricingService(new WeeklyPricingStrategy());
        LocalDate start = LocalDate.of(2030, 1, 10);

        assertPrice("100.00", pricing, start, 1);
        assertPrice("600.00", pricing, start, 6);
        assertPrice("600.00", pricing, start, 7);
        assertPrice("700.00", pricing, start, 8);
        assertPrice("1200.00", pricing, start, 14);
    }

    @Test
    void seasonalPricingChargesMoreOnlyForDaysInSeason() {
        PricingService pricing = new PricingService(new SeasonalPricingStrategy());

        assertPrice("100.00", pricing, LocalDate.of(2030, 5, 31), 1);
        assertPrice("220.00", pricing, LocalDate.of(2030, 5, 31), 2);
        assertPrice("120.00", pricing, LocalDate.of(2030, 6, 1), 1);
        assertPrice("220.00", pricing, LocalDate.of(2030, 8, 31), 2);
        assertPrice("100.00", pricing, LocalDate.of(2030, 9, 1), 1);
    }

    private void assertPrice(String expected, PricingService pricing,
                             LocalDate pickup, long days) {
        Vehicle vehicle = new Vehicle("V-TEST", "34 TST 001", "Toyota", "Corolla",
                2022, new BigDecimal("100.00"), true);
        Customer customer = new Customer("C-TEST", "Test Customer",
                "test@example.com", "05550000000");
        Rental rental = new Rental("R-TEST", customer, vehicle,
                pickup, pickup.plusDays(days));

        assertEquals(new BigDecimal(expected), pricing.calculatePrice(rental),
                "pickup=" + pickup + ", days=" + days);
    }
}
