package com.carrental.repository;

import com.carrental.model.Vehicle;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryVehicleRepositoryTest {

    private Vehicle vehicle(String id, String plate) {
        return new Vehicle(
                id, plate, "Toyota", "Corolla", 2022,
                new BigDecimal("1500.00"), true
        );
    }

    @Test
    void kaydedilenAraciBulurVeListeler() {
        VehicleRepository repository = new InMemoryVehicleRepository();
        Vehicle car = vehicle("V001", "34 ABC 123");

        repository.save(car);

        assertEquals(1, repository.findAll().size());
        assertEquals(car, repository.findById("V001").orElseThrow());
    }

    @Test
    void ayniKimlikleIkinciAraciReddeder() {
        VehicleRepository repository = new InMemoryVehicleRepository();
        repository.save(vehicle("V001", "34 ABC 123"));

        assertThrows(IllegalArgumentException.class, () ->
                repository.save(vehicle("V001", "06 XYZ 789"))
        );
    }

    @Test
    void ayniPlakaylaIkinciAraciReddeder() {
        VehicleRepository repository = new InMemoryVehicleRepository();
        repository.save(vehicle("V001", "34 ABC 123"));

        assertThrows(IllegalArgumentException.class, () ->
                repository.save(vehicle("V002", "34 ABC 123"))
        );
    }

    @Test
    void bulunmayanAracIcinBosSonucDoner() {
        VehicleRepository repository = new InMemoryVehicleRepository();

        assertTrue(repository.findById("V999").isEmpty());
    }
}

