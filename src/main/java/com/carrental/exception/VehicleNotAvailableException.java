package com.carrental.exception;

/**
 * Thrown when a requested vehicle cannot be reserved or picked up because
 * it has an overlapping reservation or is not in an available status.
 */
public class VehicleNotAvailableException extends DomainException {

    /**
     * Constructs a new exception indicating that the vehicle is unavailable.
     *
     * @param message detail message explaining why the vehicle is unavailable
     */
    public VehicleNotAvailableException(String message) {
        super(message);
    }
}
