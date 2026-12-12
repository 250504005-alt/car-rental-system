package com.carrental.service;

import com.carrental.model.Vehicle;
import com.carrental.repository.InMemoryVehicleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class VehicleServiceRepositoryTest {

    @Test
    void repositoryRejectsDuplicateIdAndDuplicateLicensePlate() {
        InMemoryVehicleRepository repository = new InMemoryVehicleRepository();
        Vehicle first = new Vehicle("V-1", "34ABC123", "Fiat", "Egea", 2024, new BigDecimal("900.00"), true);
        Vehicle duplicateId = new Vehicle("V-1", "34DEF456", "Renault", "Clio", 2023, new BigDecimal("850.00"), true);
        Vehicle duplicatePlate = new Vehicle("V-2", "34ABC123", "Toyota", "Corolla", 2024, new BigDecimal("1200.00"), true);

        repository.save(first);

        assertThrows(IllegalArgumentException.class, () -> repository.save(duplicateId));
        assertThrows(IllegalArgumentException.class, () -> repository.save(duplicatePlate));
        assertTrue(repository.findById("V-1").isPresent());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void vehicleServiceRejectsInvalidDateRangeAndReturnsAvailableVehicles() {
        InMemoryVehicleRepository repository = new InMemoryVehicleRepository();
        Vehicle vehicle = new Vehicle("V-10", "35KLM789", "Hyundai", "i20", 2024, new BigDecimal("950.00"), true);
        repository.save(vehicle);

        VehicleService service = new VehicleService(repository, new RentalService());
        LocalDate pickup = LocalDate.of(2026, 12, 15);
        LocalDate sameDayReturn = LocalDate.of(2026, 12, 15);
        LocalDate validReturn = LocalDate.of(2026, 12, 18);

        assertThrows(IllegalArgumentException.class,
                () -> service.findAvailableVehicles(pickup, sameDayReturn));

        List<Vehicle> available = service.findAvailableVehicles(pickup, validReturn);
        assertEquals(1, available.size());
        assertEquals("V-10", available.get(0).getId());
    }
}
