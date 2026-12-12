package com.carrental.repository;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryContractTest {

    @TempDir
    Path tempDir;

    @Test
    void inMemoryRepositoriesFollowContract() {
        verifyContract(
                new InMemoryVehicleRepository(),
                new InMemoryRentalRepository());
    }

    @Test
    void jdbcRepositoriesFollowContract() {
        String url = "jdbc:h2:file:"
                + tempDir.resolve("repository-test").toAbsolutePath()
                        .toString().replace('\\', '/');

        verifyContract(
                new JdbcVehicleRepository(url),
                new JdbcRentalRepository(url));
    }

    private void verifyContract(VehicleRepository vehicles, RentalRepository rentals) {
        assertTrue(vehicles.findAll().isEmpty());
        assertTrue(vehicles.findById("missing").isEmpty());
        assertTrue(rentals.findAll().isEmpty());

        Vehicle vehicle = new Vehicle(
                "V-TEST", "34 TST 001", "Toyota", "Corolla",
                2022, new BigDecimal("1500.00"), true);
        vehicles.save(vehicle);

        assertEquals(1, vehicles.findAll().size());
        Vehicle savedVehicle = vehicles.findById("V-TEST").orElseThrow();
        assertEquals(0, vehicle.getDailyRate().compareTo(savedVehicle.getDailyRate()));

        Customer customer = new Customer(
                "C-TEST", "Test Customer", "test@example.com", "05550000000");
        LocalDate pickup = LocalDate.of(2030, 1, 10);
        Rental rental = new Rental("R-TEST", customer, vehicle, pickup, pickup.plusDays(2))
                .withTotalPrice(new BigDecimal("2750.00"))
                .withStatus("CONFIRMED");

        rentals.save(rental);

        var records = rentals.findAll();
        assertEquals(1, records.size());
        Rental saved = records.get(0);
        assertEquals(rental.getId(), saved.getId());
        assertEquals(rental.getPickupDate(), saved.getPickupDate());
        assertEquals(rental.getReturnDate(), saved.getReturnDate());
        assertEquals(rental.getStatus(), saved.getStatus());
        assertEquals(0, rental.getTotalPrice().compareTo(saved.getTotalPrice()));
    }
}
