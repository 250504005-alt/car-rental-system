package com.carrental.state;

/**
 * Represents a state in the reservation lifecycle and defines allowed transitions.
 */
public interface ReservationState {

    String getName();

    void pay(ReservationContext context);

    void pickUp(ReservationContext context);

    void returnVehicle(ReservationContext context);

    void cancel(ReservationContext context);
}
