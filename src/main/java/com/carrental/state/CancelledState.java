package com.carrental.state;

import com.carrental.exception.InvalidReservationException;

/**
 * Terminal state for a cancelled reservation.
 */
public class CancelledState implements ReservationState {

    @Override
    public String getName() {
        return "CANCELLED";
    }

    @Override
    public void pay(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot pay for CANCELLED reservation " + context.getReservationId());
    }

    @Override
    public void pickUp(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot pick up vehicle for CANCELLED reservation " + context.getReservationId());
    }

    @Override
    public void returnVehicle(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot return vehicle for CANCELLED reservation " + context.getReservationId());
    }

    @Override
    public void cancel(ReservationContext context) {
        throw new InvalidReservationException(
                "Reservation " + context.getReservationId() + " is already CANCELLED");
    }
}
