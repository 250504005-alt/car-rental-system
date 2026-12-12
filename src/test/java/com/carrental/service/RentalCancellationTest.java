package com.carrental.service;

import com.carrental.exception.InvalidReservationException;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.repository.InMemoryRentalRepository;
import com.carrental.repository.JdbcRentalRepository;
import com.carrental.repository.RentalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class RentalCancellationTest {

    @Test
    void cancellingReleasesDatesInMemory() {
        verifyCancellation(new InMemoryRentalRepository());
    }

    @Test
    void cancellingReleasesDatesInJdbcAndSurvivesReopen() {
        String url = "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        RentalRepository repository = new JdbcRentalRepository(url);
        verifyCancellation(repository);

        RentalRepository reopened = new JdbcRentalRepository(url);
        assertEquals(2, reopened.findAll().size());
        assertTrue(reopened.findAll().stream().anyMatch(
                rental -> rental.getId().equals("R-1")
                        && rental.getStatus().equals("CANCELLED")));
        assertTrue(reopened.findAll().stream().anyMatch(
                rental -> rental.getId().equals("R-2")
                        && rental.getStatus().equals("PENDING")));
    }

    private void verifyCancellation(RentalRepository repository) {
        RentalService service = new RentalService(repository);
        Vehicle vehicle = new Vehicle(
                "V-1", "34ABC123", "Fiat", "Egea", 2024,
                new BigDecimal("1000.00"), true
        );
        Customer customer = new Customer(
                "C-1", "Ada Yilmaz", "ada@example.com", "5551234567"
        );
        LocalDate start = LocalDate.of(2027, 1, 10);
        LocalDate end = start.plusDays(2);

        Rental created = service.createRental(
                "R-1", customer, vehicle, start, end
        );
        assertEquals("PENDING", created.getStatus());
        assertFalse(service.isAvailable(vehicle, start, end));

        Rental cancelled = service.cancelRental("R-1");
        assertEquals("CANCELLED", cancelled.getStatus());
        assertTrue(service.isAvailable(vehicle, start, end));
        assertEquals(1, repository.findAll().size());

        assertThrows(InvalidReservationException.class,
                () -> service.cancelRental("R-1"));
        service.createRental("R-2", customer, vehicle, start, end);
        assertEquals(2, repository.findAll().size());
    }
}
