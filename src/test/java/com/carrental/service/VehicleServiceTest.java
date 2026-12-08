package com.carrental.service;

import com.carrental.model.Customer;
import com.carrental.model.Vehicle;
import com.carrental.repository.InMemoryVehicleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VehicleServiceTest {
    private InMemoryVehicleRepository vehicleRepository;
    private RentalService rentalService;
    private VehicleService vehicleService;
    private Vehicle car1;
    private Vehicle car2;
    private Customer customer;

    @BeforeEach
    void setUp() {
        vehicleRepository = new InMemoryVehicleRepository();
        rentalService = new RentalService();
        vehicleService = new VehicleService(
                vehicleRepository, rentalService
        );

        car1 = new Vehicle(
                "V001", "34 ABC 123", "Toyota", "Corolla", 2022,
                new BigDecimal("1500.00"), true
        );
        car2 = new Vehicle(
                "V002", "06 XYZ 789", "Renault", "Clio", 2023,
                new BigDecimal("1200.00"), true
        );
        customer = new Customer(
                "C001", "Ayşe Yılmaz", "ayse@example.com", "0555 123 45 67"
        );

        vehicleRepository.save(car1);
        vehicleRepository.save(car2);
    }

    @Test
    void kiralamaYokkenIkiAraciDaListeler() {
        List<Vehicle> result = vehicleService.findAvailableVehicles(
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );

        assertEquals(2, result.size());
        assertTrue(result.contains(car1));
        assertTrue(result.contains(car2));
    }

    @Test
    void DoluAraciListedenCikarir() {
        rentalService.createRental(
                "R001", customer, car1,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );

        List<Vehicle> result = vehicleService.findAvailableVehicles(
                LocalDate.of(2027, 1, 2),
                LocalDate.of(2027, 1, 4)
        );

        assertEquals(List.of(car2), result);
    }

    @Test
    void bitisikTarihteAraciYenidenListeler() {
        rentalService.createRental(
                "R001", customer, car1,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );

        List<Vehicle> result = vehicleService.findAvailableVehicles(
                LocalDate.of(2027, 1, 3),
                LocalDate.of(2027, 1, 5)
        );

        assertTrue(result.contains(car1));
    }

    @Test
    void kullanimaKapaliAraciListedenCikarir() {
        car1.setAvailable(false);

        List<Vehicle> result = vehicleService.findAvailableVehicles(
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 1, 3)
        );

        assertEquals(List.of(car2), result);
    }
}

