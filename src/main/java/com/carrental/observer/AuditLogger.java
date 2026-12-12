package com.carrental.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Concrete observer recording reservation lifecycle events for auditing.
 */
public class AuditLogger implements ReservationObserver {

    private final List<String> logs = new ArrayList<>();

    @Override
    public void onReservationEvent(ReservationEvent event) {
        String entry = "[" + event.getType() + "] Reservation " + event.getReservationId()
                + (event.getDetails().isEmpty() ? "" : " - " + event.getDetails());
        logs.add(entry);
    }

    public List<String> getLogs() {
        return Collections.unmodifiableList(logs);
    }
}
