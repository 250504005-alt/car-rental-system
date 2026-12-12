package com.carrental.factory;

import com.carrental.model.Vehicle;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class VehicleFactoryTest {

    private final VehicleFactory factory = new VehicleFactory();

    @Test
    void createsAvailableVehiclesWithCategoryDefaultRates() {
        Vehicle economy = factory.createVehicle("V-1", "34ABC123", "Fiat", "Egea", 2024, VehicleType.ECONOMY);
        Vehicle suv = factory.createVehicle("V-2", "35XYZ789", "Hyundai", "Tucson", 2025, VehicleType.SUV);

        assertEquals(new BigDecimal("900.00"), economy.getDailyRate());
        assertTrue(economy.isAvailable());
        assertEquals(new BigDecimal("1950.00"), suv.getDailyRate());
        assertEquals("Hyundai Tucson (35XYZ789)", suv.toString());
    }

    @Test
    void rejectsNonPositiveCustomDailyRate() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.createVehicleWithRate(
                        "V-3", "06DEF456", "Toyota", "Corolla", 2023, VehicleType.SEDAN, BigDecimal.ZERO));
    }
}
