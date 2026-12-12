package com.carrental.state;

import com.carrental.exception.InvalidReservationException;

/**
 * Terminal state after the vehicle is returned and rental is completed.
 */
public class CompletedState implements ReservationState {

    @Override
    public String getName() {
        return "COMPLETED";
    }

    @Override
    public void pay(ReservationContext context) {
        throw new InvalidReservationException(
                "Reservation " + context.getReservationId() + " is already COMPLETED");
    }

    @Override
    public void pickUp(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot pick up vehicle for COMPLETED reservation " + context.getReservationId());
    }

    @Override
    public void returnVehicle(ReservationContext context) {
        throw new InvalidReservationException(
                "Reservation " + context.getReservationId() + " is already COMPLETED");
    }

    @Override
    public void cancel(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot cancel a COMPLETED reservation " + context.getReservationId());
    }
}
