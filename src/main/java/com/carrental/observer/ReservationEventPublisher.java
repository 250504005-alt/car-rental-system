package com.carrental.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Subject / publisher maintaining registered reservation observers and broadcasting events.
 */
public class ReservationEventPublisher {

    private final List<ReservationObserver> observers = new ArrayList<>();

    public void addObserver(ReservationObserver observer) {
        Objects.requireNonNull(observer, "observer must not be null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(ReservationObserver observer) {
        observers.remove(observer);
    }

    public List<ReservationObserver> getObservers() {
        return Collections.unmodifiableList(observers);
    }

    public void notifyObservers(ReservationEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        for (ReservationObserver observer : new ArrayList<>(observers)) {
            observer.onReservationEvent(event);
        }
    }
}
