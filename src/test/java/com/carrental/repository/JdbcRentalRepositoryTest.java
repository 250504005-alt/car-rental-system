package com.carrental.repository;

import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class JdbcRentalRepositoryTest {

    @Test
    void savesReadsAndUpdatesRental() {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        RentalRepository repository = new JdbcRentalRepository(url);

        Customer customer = new Customer(
                "C-1", "Ada Yilmaz", "ada@example.com", "5551234567"
        );
        Vehicle vehicle = new Vehicle(
                "V-1", "34ABC123", "Fiat", "Egea",
                2024, new BigDecimal("1000.00"), true
        );
        Rental rental = new Rental(
                "R-1", customer, vehicle,
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 3)
        ).withTotalPrice(new BigDecimal("1750.50"));

        repository.save(rental);

        RentalRepository reopened = new JdbcRentalRepository(url);
        List<Rental> saved = reopened.findAll();

        assertEquals(1, saved.size());
        assertEquals("R-1", saved.get(0).getId());
        assertEquals("Ada Yilmaz", saved.get(0).getCustomer().getFullName());
        assertEquals("34ABC123", saved.get(0).getVehicle().getLicensePlate());
        assertEquals(new BigDecimal("1750.50"), saved.get(0).getTotalPrice());
        assertEquals(LocalDate.of(2026, 6, 3), saved.get(0).getReturnDate());

        reopened.save(rental.withTotalPrice(new BigDecimal("1800.00")));

        assertEquals(1, repository.findAll().size());
        assertEquals(new BigDecimal("1800.00"),
                repository.findAll().get(0).getTotalPrice());
    }
}