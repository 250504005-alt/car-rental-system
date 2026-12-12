package com.carrental.repository;

import com.carrental.model.Vehicle;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class JdbcVehicleRepositoryTest {

    @Test
    void savesFindsAndUpdatesVehicle() {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        VehicleRepository repository = new JdbcVehicleRepository(url);
        Vehicle vehicle = new Vehicle(
                "V-1", "34ABC123", "Fiat", "Egea",
                2024, new BigDecimal("1000.00"), true
        );

        repository.save(vehicle);

        assertEquals(1, repository.findAll().size());
        assertEquals("34ABC123",
                repository.findById("V-1").orElseThrow().getLicensePlate());
        assertTrue(repository.findById("V-1").orElseThrow().isAvailable());
        assertFalse(repository.findById("V-unknown").isPresent());

        vehicle.setAvailable(false);
        repository.save(vehicle);

        assertEquals(1, repository.findAll().size());
        assertFalse(repository.findById("V-1").orElseThrow().isAvailable());
    }
}