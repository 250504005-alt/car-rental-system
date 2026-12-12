package com.carrental.state;

import com.carrental.exception.InvalidReservationException;

/**
 * Rental state while the vehicle is picked up and actively in use.
 */
public class ActiveState implements ReservationState {

    @Override
    public String getName() {
        return "ACTIVE";
    }

    @Override
    public void pay(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot pay while reservation " + context.getReservationId() + " is ACTIVE");
    }

    @Override
    public void pickUp(ReservationContext context) {
        throw new InvalidReservationException(
                "Vehicle for reservation " + context.getReservationId() + " is already picked up");
    }

    @Override
    public void returnVehicle(ReservationContext context) {
        context.setState(new CompletedState());
    }

    @Override
    public void cancel(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot cancel an ACTIVE reservation " + context.getReservationId());
    }
}
