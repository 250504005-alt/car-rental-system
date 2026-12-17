package com.carrental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.carrental.model.AdditionalService;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.pricing.DailyPricingStrategy;
import com.carrental.repository.InMemoryRentalRepository;
import com.carrental.repository.InMemoryVehicleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EndToEndRentalFlowTest {

    @Test
    void searchesReservesPricesConfirmsAndReturnsWithLateFee() {
        InMemoryVehicleRepository vehicleRepo = new InMemoryVehicleRepository();
        InMemoryRentalRepository rentalRepo = new InMemoryRentalRepository();

        Vehicle corolla = new Vehicle("V-E2E-1", "34 E2E 001", "Toyota", "Corolla",
                2024, new BigDecimal("1000.00"), true);
        vehicleRepo.save(corolla);

        Customer customer = new Customer("C-E2E-1", "Elif Demir", "elif@example.com",
                "05550009988", 26, 5);

        RentalService rentalService = new RentalService(rentalRepo);
        VehicleService vehicleService = new VehicleService(vehicleRepo, rentalService);
        PricingService pricingService = new PricingService(new DailyPricingStrategy());

        LocalDate pickup = LocalDate.of(2027, 7, 10);
        LocalDate plannedReturn = LocalDate.of(2027, 7, 13);

        List<Vehicle> available = vehicleService.findAvailableVehicles(pickup, plannedReturn);
        assertEquals(1, available.size());
        assertEquals("V-E2E-1", available.get(0).getId());

        Rental created = rentalService.createRental("R-E2E-1", customer, corolla, pickup, plannedReturn);
        assertEquals("PENDING", created.getStatus());
        assertFalse(rentalService.isAvailable(corolla, pickup, plannedReturn));

        Set<AdditionalService> addOns = EnumSet.of(AdditionalService.INSURANCE, AdditionalService.GPS);
        BigDecimal totalWithAddOns = pricingService.calculateTotal(created, addOns);
        assertEquals(new BigDecimal("3600.00"), totalWithAddOns);

        Rental confirmed = created.withTotalPrice(totalWithAddOns).withStatus("CONFIRMED");
        rentalRepo.save(confirmed);

        Rental returned = rentalService.returnRental("R-E2E-1", plannedReturn.plusDays(2));
        assertEquals("COMPLETED", returned.getStatus());
        assertEquals(new BigDecimal("6600.00"), returned.getTotalPrice());
        assertEquals(1, rentalRepo.findAll().size());
        assertEquals("COMPLETED", rentalRepo.findAll().get(0).getStatus());
    }
}
