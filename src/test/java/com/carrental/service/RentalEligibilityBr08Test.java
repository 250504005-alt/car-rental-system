package com.carrental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.repository.InMemoryRentalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RentalEligibilityBr08Test {

    private Vehicle sampleVehicle() {
        return new Vehicle("V-BR08", "34 BR 008", "Honda", "Civic", 2023, new BigDecimal("1200.00"), true);
    }

    @Test
    void allowsRentalWhenAgeIsAtLeast21AndLicenseYearsAtLeast2() {
        RentalService service = new RentalService(new InMemoryRentalRepository());
        Customer eligible = new Customer("C-OK", "Zeynep Kaya", "zeynep@example.com", "05550001122", 21, 2);
        LocalDate pickup = LocalDate.of(2027, 5, 10);
        LocalDate returnDate = pickup.plusDays(2);

        Rental created = service.createRental("R-OK", eligible, sampleVehicle(), pickup, returnDate);
        assertNotNull(created);
        assertEquals("R-OK", created.getId());
    }

    @Test
    void rejectsRentalWhenCustomerIsUnder21() {
        RentalService service = new RentalService(new InMemoryRentalRepository());
        Customer underage = new Customer("C-YOUNG", "Efe Demir", "efe@example.com", "05550001133", 20, 3);
        LocalDate pickup = LocalDate.of(2027, 5, 10);
        LocalDate returnDate = pickup.plusDays(2);

        assertThrows(IllegalArgumentException.class,
                () -> service.createRental("R-YOUNG", underage, sampleVehicle(), pickup, returnDate));
    }

    @Test
    void rejectsRentalWhenLicenseTenureIsUnder2Years() {
        RentalService service = new RentalService(new InMemoryRentalRepository());
        Customer newDriver = new Customer("C-NEWDRV", "Mert Acar", "mert@example.com", "05550001144", 24, 1);
        LocalDate pickup = LocalDate.of(2027, 5, 10);
        LocalDate returnDate = pickup.plusDays(2);

        assertThrows(IllegalArgumentException.class,
                () -> service.createRental("R-NEWDRV", newDriver, sampleVehicle(), pickup, returnDate));
    }
}
