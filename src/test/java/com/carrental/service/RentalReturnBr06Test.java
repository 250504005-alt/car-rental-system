package com.carrental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.carrental.exception.InvalidReservationException;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.model.Vehicle;
import com.carrental.repository.InMemoryRentalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RentalReturnBr06Test {

    private Vehicle sampleVehicle() {
        return new Vehicle("V-BR06", "34 BR 006", "Toyota", "Corolla", 2023, new BigDecimal("1000.00"), true);
    }

    private Customer sampleCustomer() {
        return new Customer("C-BR06", "Deniz Kara", "deniz@example.com", "05550002233", 28, 6);
    }

    @Test
    void returnsOnTimeWithoutExtraLateFee() {
        InMemoryRentalRepository repo = new InMemoryRentalRepository();
        RentalService service = new RentalService(repo);
        LocalDate pickup = LocalDate.of(2027, 6, 1);
        LocalDate plannedReturn = LocalDate.of(2027, 6, 4);

        service.createRental("R-ONTIME", sampleCustomer(), sampleVehicle(), pickup, plannedReturn);
        Rental returned = service.returnRental("R-ONTIME", plannedReturn);

        assertEquals("COMPLETED", returned.getStatus());
        assertEquals(new BigDecimal("3000.00"), returned.getTotalPrice());
    }

    @Test
    void appliesLateFeeWhenReturnedAfterPlannedDate() {
        InMemoryRentalRepository repo = new InMemoryRentalRepository();
        RentalService service = new RentalService(repo);
        LocalDate pickup = LocalDate.of(2027, 6, 1);
        LocalDate plannedReturn = LocalDate.of(2027, 6, 4);
        LocalDate actualReturn = LocalDate.of(2027, 6, 6);

        service.createRental("R-LATE", sampleCustomer(), sampleVehicle(), pickup, plannedReturn);
        Rental returned = service.returnRental("R-LATE", actualReturn);

        assertEquals("COMPLETED", returned.getStatus());
        assertEquals(new BigDecimal("6000.00"), returned.getTotalPrice());
    }

    @Test
    void rejectsReturningCancelledRental() {
        InMemoryRentalRepository repo = new InMemoryRentalRepository();
        RentalService service = new RentalService(repo);
        LocalDate pickup = LocalDate.of(2027, 6, 1);
        LocalDate plannedReturn = LocalDate.of(2027, 6, 3);

        service.createRental("R-CANC", sampleCustomer(), sampleVehicle(), pickup, plannedReturn);
        service.cancelRental("R-CANC");

        assertThrows(InvalidReservationException.class,
                () -> service.returnRental("R-CANC", plannedReturn));
    }

    @Test
    void rejectsReturningAlreadyCompletedRental() {
        InMemoryRentalRepository repo = new InMemoryRentalRepository();
        RentalService service = new RentalService(repo);
        LocalDate pickup = LocalDate.of(2027, 6, 1);
        LocalDate plannedReturn = LocalDate.of(2027, 6, 3);

        service.createRental("R-COMP", sampleCustomer(), sampleVehicle(), pickup, plannedReturn);
        service.returnRental("R-COMP", plannedReturn);

        assertThrows(InvalidReservationException.class,
                () -> service.returnRental("R-COMP", plannedReturn.plusDays(1)));
    }
}
