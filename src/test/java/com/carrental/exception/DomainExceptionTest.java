package com.carrental.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import org.junit.jupiter.api.Test;

/**
 * Unit tests verifying the custom domain exception hierarchy.
 */
class DomainExceptionTest {

    @Test
    void vehicleNotAvailableExceptionInheritsFromDomainException() {
        VehicleNotAvailableException ex =
                new VehicleNotAvailableException("Vehicle V001 is already booked");

        assertInstanceOf(DomainException.class, ex);
        assertEquals("Vehicle V001 is already booked", ex.getMessage());
    }

    @Test
    void invalidReservationExceptionInheritsFromDomainException() {
        InvalidReservationException ex =
                new InvalidReservationException("Cannot cancel a completed reservation");

        assertInstanceOf(DomainException.class, ex);
        assertEquals("Cannot cancel a completed reservation", ex.getMessage());
    }
}
