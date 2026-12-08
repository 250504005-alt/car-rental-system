package com.carrental.service;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.pricing.DailyPricingStrategy;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PricingServiceTest {

    private Rental rental() {
        Customer customer = new Customer(
                "C001", "Ayşe Yılmaz", "ayse@example.com", "0555 123 45 67"
        );

        Vehicle vehicle = new Vehicle(
                "V001", "34 ABC 123", "Toyota", "Corolla", 2022,
                new BigDecimal("1500.00"), true
        );

        return new Rental(
                "R001", customer, vehicle,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );
    }

    @Test
    void gunlukStratejiMevcutFiyatiHesaplar() {
        PricingService service = new PricingService(
                new DailyPricingStrategy()
        );

        assertEquals(
                new BigDecimal("3000.00"),
                service.calculatePrice(rental())
        );
    }

    @Test
    void farkliStratejiVerilinceOnuKullanir() {
        // İndirim burada yalnızca Strategy değişimini göstermek için test örneğidir.
        PricingService service = new PricingService(
                rental -> rental.getTotalPrice()
                        .multiply(new BigDecimal("0.90"))
        );

        assertEquals(
                new BigDecimal("2700.0000"),
                service.calculatePrice(rental())
        );
    }

    @Test
    void negatifFiyatUretenStratejiyiReddeder() {
        PricingService service = new PricingService(
                rental -> new BigDecimal("-1")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculatePrice(rental())
        );
    }
}

