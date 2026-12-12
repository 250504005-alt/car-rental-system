package com.carrental.service;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.repository.InMemoryRentalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class RentalServiceRepositoryTest {

    @Test
    void createsRentalAndDetectsOverlappingDates() {
        InMemoryRentalRepository repository = new InMemoryRentalRepository();
        RentalService service = new RentalService(repository);

        Customer customer = new Customer("C-1", "Ayse Yilmaz", "ayse@example.com", "05551112233");
        Vehicle vehicle = new Vehicle("V-1", "34ABC123", "Fiat", "Egea", 2024, new BigDecimal("1000.00"), true);

        Rental first = service.createRental(
                "R-1",
                customer,
                vehicle,
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 23));

        assertEquals("R-1", first.getId());
        assertEquals(3L, first.getRentalDays());
        assertEquals(new BigDecimal("3000.00"), first.getTotalPrice());
        assertEquals(1, repository.findAll().size());
        assertEquals("R-1", repository.findAll().get(0).getId());
        assertFalse(service.isAvailable(vehicle, LocalDate.of(2026, 12, 22), LocalDate.of(2026, 12, 25)));
        assertTrue(service.isAvailable(vehicle, LocalDate.of(2026, 12, 23), LocalDate.of(2026, 12, 26)));

        assertThrows(IllegalArgumentException.class,
                () -> service.createRental(
                        "R-1",
                        customer,
                        vehicle,
                        LocalDate.of(2026, 12, 24),
                        LocalDate.of(2026, 12, 26)));
    }
}
