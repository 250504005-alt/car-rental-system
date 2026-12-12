package com.carrental.observer;

/**
 * Event types emitted during a reservation's lifecycle.
 */
public enum ReservationEventType {
    CREATED,
    CONFIRMED,
    PICKED_UP,
    RETURNED,
    CANCELLED
}
