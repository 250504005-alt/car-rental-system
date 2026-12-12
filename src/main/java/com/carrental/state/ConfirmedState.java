package com.carrental.state;

import com.carrental.exception.InvalidReservationException;

/**
 * Paid reservation state ready for vehicle pickup or cancellation.
 */
public class ConfirmedState implements ReservationState {

    @Override
    public String getName() {
        return "CONFIRMED";
    }

    @Override
    public void pay(ReservationContext context) {
        throw new InvalidReservationException(
                "Reservation " + context.getReservationId() + " is already CONFIRMED");
    }

    @Override
    public void pickUp(ReservationContext context) {
        context.setState(new ActiveState());
    }

    @Override
    public void returnVehicle(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot return vehicle while reservation " + context.getReservationId() + " is CONFIRMED");
    }

    @Override
    public void cancel(ReservationContext context) {
        context.setState(new CancelledState());
    }
}
