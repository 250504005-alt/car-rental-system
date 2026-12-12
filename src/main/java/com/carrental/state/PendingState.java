package com.carrental.state;

import com.carrental.exception.InvalidReservationException;

/**
 * Initial reservation state awaiting payment confirmation or cancellation.
 */
public class PendingState implements ReservationState {

    @Override
    public String getName() {
        return "PENDING";
    }

    @Override
    public void pay(ReservationContext context) {
        context.setState(new ConfirmedState());
    }

    @Override
    public void pickUp(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot pick up vehicle while reservation " + context.getReservationId() + " is PENDING");
    }

    @Override
    public void returnVehicle(ReservationContext context) {
        throw new InvalidReservationException(
                "Cannot return vehicle while reservation " + context.getReservationId() + " is PENDING");
    }

    @Override
    public void cancel(ReservationContext context) {
        context.setState(new CancelledState());
    }
}
