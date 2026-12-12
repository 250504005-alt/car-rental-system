package com.carrental.exception;

/**
 * Thrown when a reservation operation violates business invariants, such as
 * invalid rental dates, missing customer eligibility, or disallowed state transitions.
 */
public class InvalidReservationException extends DomainException {

    /**
     * Constructs a new exception for an invalid reservation operation.
     *
     * @param message detail message explaining the reservation rule violation
     */
    public InvalidReservationException(String message) {
        super(message);
    }
}
