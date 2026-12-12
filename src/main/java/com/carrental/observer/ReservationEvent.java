package com.carrental.observer;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable event payload published to registered {@link ReservationObserver}s.
 */
public final class ReservationEvent {

    private final String reservationId;
    private final ReservationEventType type;
    private final String details;
    private final LocalDateTime occurredAt;

    public ReservationEvent(String reservationId, ReservationEventType type, String details) {
        this.reservationId = Objects.requireNonNull(reservationId, "reservationId must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.details = details == null ? "" : details;
        this.occurredAt = LocalDateTime.now();
    }

    public String getReservationId() {
        return reservationId;
    }

    public ReservationEventType getType() {
        return type;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}
