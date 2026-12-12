package com.carrental.observer;

import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ReservationObserverTest {

    @Test
    void notifiesAllSubscribedObserversInOrder() {
        ReservationEventPublisher publisher = new ReservationEventPublisher();
        AuditLogger auditLogger = new AuditLogger();
        List<ReservationEventType> received = new ArrayList<>();

        publisher.addObserver(auditLogger);
        publisher.addObserver(event -> received.add(event.getType()));

        publisher.notifyObservers(new ReservationEvent("R-100", ReservationEventType.CREATED, "Initial booking"));
        publisher.notifyObservers(new ReservationEvent("R-100", ReservationEventType.CONFIRMED, "Payment received"));

        assertEquals(2, auditLogger.getLogs().size());
        assertTrue(auditLogger.getLogs().get(0).contains("[CREATED] Reservation R-100"));
        assertEquals(List.of(ReservationEventType.CREATED, ReservationEventType.CONFIRMED), received);
    }

    @Test
    void removedObserverStopsReceivingEvents() {
        ReservationEventPublisher publisher = new ReservationEventPublisher();
        AuditLogger auditLogger = new AuditLogger();

        publisher.addObserver(auditLogger);
        publisher.removeObserver(auditLogger);

        publisher.notifyObservers(new ReservationEvent("R-101", ReservationEventType.CANCELLED, "Cancelled by user"));
        assertTrue(auditLogger.getLogs().isEmpty());
    }
}
