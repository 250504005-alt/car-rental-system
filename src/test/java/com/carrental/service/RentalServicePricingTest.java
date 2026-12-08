package com.carrental.service;

import com.carrental.model.Customer;
import com.carrental.model.Vehicle;
import com.carrental.repository.InMemoryRentalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RentalServicePricingTest {

    private Customer customer() {
        return new Customer(
                "C001", "Ayşe Yılmaz", "ayse@example.com", "0555 123 45 67"
        );
    }

    private Vehicle vehicle() {
        return new Vehicle(
                "V001", "34 ABC 123", "Toyota", "Corolla", 2022,
                new BigDecimal("1500.00"), true
        );
    }

    @Test
    void varsayilanStratejiGunlukUcretiKaydeder() {
        RentalService service = new RentalService();

        var rental = service.createRental(
                "R001", customer(), vehicle(),
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );

        assertEquals(
                new BigDecimal("3000.00"),
                rental.getTotalPrice()
        );
    }

    @Test
    void secilenStratejininFiyatiniKiralamayaKaydeder() {
        InMemoryRentalRepository repository =
                new InMemoryRentalRepository();

        PricingService pricingService = new PricingService(
                rental -> rental.getTotalPrice()
                        .multiply(new BigDecimal("0.90"))
        );

        RentalService service = new RentalService(
                repository, pricingService
        );

        var rental = service.createRental(
                "R001", customer(), vehicle(),
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );

        assertEquals(
                new BigDecimal("2700.0000"),
                rental.getTotalPrice()
        );
        assertEquals(
                rental.getTotalPrice(),
                repository.findAll().get(0).getTotalPrice()
        );
    }
}

