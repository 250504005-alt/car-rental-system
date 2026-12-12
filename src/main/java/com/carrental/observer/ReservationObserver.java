package com.carrental.observer;

/**
 * Observer contract notified whenever a reservation lifecycle event occurs.
 */
public interface ReservationObserver {

    void onReservationEvent(ReservationEvent event);
}
