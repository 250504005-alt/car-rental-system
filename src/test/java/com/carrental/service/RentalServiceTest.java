package com.carrental.service;

import com.carrental.exception.VehicleNotAvailableException;
import com.carrental.model.Customer;
import com.carrental.model.Vehicle;
import com.carrental.repository.InMemoryRentalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RentalServiceTest {
    private RentalService service;
    private Customer customer;
    private Vehicle vehicle;

    @BeforeEach
    void setUp() {
        service = new RentalService(new InMemoryRentalRepository());
        customer = new Customer(
                "C001", "Ayşe Yılmaz", "ayse@example.com", "0555 123 45 67"
        );
        vehicle = new Vehicle(
                "V001", "34 ABC 123", "Toyota", "Corolla", 2022,
                new BigDecimal("1500.00"), true
        );
    }

    @Test
    void toplamUcretiHesaplar() {
        var rental = service.createRental(
                "R001", customer, vehicle,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );

        assertEquals(2, rental.getRentalDays());
        assertEquals(new BigDecimal("3000.00"), rental.getTotalPrice());
    }

    @Test
    void ayniTarihlerdeIkinciKiralamayiReddeder() {
        service.createRental(
                "R001", customer, vehicle,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );

        assertThrows(VehicleNotAvailableException.class, () ->
                service.createRental(
                        "R002", customer, vehicle,
                        LocalDate.of(2027, 1, 1),
                        LocalDate.of(2027, 1, 3)
                )
        );
    }

    @Test
    void kismiCakismayiReddeder() {
        service.createRental(
                "R001", customer, vehicle,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 5)
        );

        assertFalse(service.isAvailable(
                vehicle,
                LocalDate.of(2027, 1, 4),
                LocalDate.of(2027, 1, 7)
        ));
    }

    @Test
    void bitisikTarihlerdeKiralamayaIzinVerir() {
        service.createRental(
                "R001", customer, vehicle,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );

        assertDoesNotThrow(() ->
                service.createRental(
                        "R002", customer, vehicle,
                        LocalDate.of(2027, 1, 3),
                        LocalDate.of(2027, 1, 5)
                )
        );
    }

    @Test
    void kullanimaKapaliAraciReddeder() {
        vehicle.setAvailable(false);

        assertThrows(VehicleNotAvailableException.class, () ->
                service.createRental(
                        "R001", customer, vehicle,
                        LocalDate.of(2027, 1, 1),
                        LocalDate.of(2027, 1, 3)
                )
        );
    }
}
