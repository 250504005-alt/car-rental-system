package com.carrental.factory;

import com.carrental.model.ElectricCar;
import com.carrental.model.SUV;
import com.carrental.model.Sedan;
import com.carrental.model.Vehicle;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VehicleTypesTest {
    private final VehicleFactory factory = new VehicleFactory();

    @Test
    void createsSedanAndSuvWithExistingRates() {
        Vehicle sedan = factory.createVehicle(
                "V-1", "34 AAA 001", "Toyota", "Corolla", 2024, VehicleType.SEDAN);
        Vehicle suv = factory.createVehicle(
                "V-2", "34 BBB 002", "Hyundai", "Tucson", 2025, VehicleType.SUV);

        assertTrue(sedan instanceof Sedan);
        assertTrue(suv instanceof SUV);
        assertEquals(0, new BigDecimal("1300.00").compareTo(sedan.getDailyRate()));
        assertEquals(0, new BigDecimal("1950.00").compareTo(suv.getDailyRate()));
    }

    @Test
    void createsElectricCarWhenRateIsProvided() {
        Vehicle electric = factory.createVehicleWithRate(
                "V-3", "34 CCC 003", "Tesla", "Model 3", 2025,
                VehicleType.ELECTRIC_CAR, new BigDecimal("2200.00"));

        assertTrue(electric instanceof ElectricCar);
        assertEquals(0, new BigDecimal("2200.00")
                .compareTo(electric.getDailyRate()));
    }

    @Test
    void rejectsElectricCarWithoutAnAgreedDefaultRate() {
        assertThrows(IllegalArgumentException.class, () ->
                factory.createVehicle(
                        "V-4", "34 DDD 004", "Tesla", "Model 3", 2025,
                        VehicleType.ELECTRIC_CAR));
    }
}
