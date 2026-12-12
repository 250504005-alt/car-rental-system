package com.carrental.service;

import com.carrental.model.AdditionalService;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.pricing.DailyPricingStrategy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AdditionalServicePricingTest {

    private final PricingService pricing = new PricingService(new DailyPricingStrategy());

    private Rental threeDayRental() {
        Customer customer = new Customer("C-1", "Test Customer", "test@example.com", "05550000000");
        Vehicle vehicle = new Vehicle("V-1", "34 TST 001", "Toyota", "Corolla",
                2022, new BigDecimal("1000.00"), true);
        return new Rental("R-1", customer, vehicle,
                LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 4));
    }

    @Test
    void noServicesKeepsBasePrice() {
        assertEquals(new BigDecimal("3000.00"),
                pricing.calculateTotal(threeDayRental(), Set.of()));
    }

    @Test
    void addsDailyFeeOfEachSelectedService() {
        // (150 + 50) * 3 days = 600
        assertEquals(new BigDecimal("3600.00"),
                pricing.calculateTotal(threeDayRental(),
                        EnumSet.of(AdditionalService.INSURANCE, AdditionalService.GPS)));
    }

    @Test
    void allServicesCombined() {
        // (150 + 50 + 40) * 3 days = 720
        assertEquals(new BigDecimal("3720.00"),
                pricing.calculateTotal(threeDayRental(), EnumSet.allOf(AdditionalService.class)));
    }

    @Test
    void rejectsNullServiceSetAndNonPositiveDays() {
        assertThrows(NullPointerException.class,
                () -> pricing.calculateTotal(threeDayRental(), null));
        assertThrows(IllegalArgumentException.class,
                () -> AdditionalService.GPS.calculateFee(0));
    }
}
