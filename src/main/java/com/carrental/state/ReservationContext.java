package com.carrental.state;

/**
 * Context contract manipulated by reservation lifecycle states.
 */
public interface ReservationContext {

    void setState(ReservationState state);

    ReservationState getState();

    String getReservationId();
}
