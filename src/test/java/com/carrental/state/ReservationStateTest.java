package com.carrental.state;

import com.carrental.exception.InvalidReservationException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class ReservationStateTest {

    private static final class StubContext implements ReservationContext {
        private ReservationState state = new PendingState();

        @Override
        public void setState(ReservationState state) {
            this.state = state;
        }

        @Override
        public ReservationState getState() {
            return state;
        }

        @Override
        public String getReservationId() {
            return "R-001";
        }
    }

    @Test
    void happyPathLifecycleTransitionsCorrectly() {
        StubContext context = new StubContext();
        assertEquals("PENDING", context.getState().getName());

        context.getState().pay(context);
        assertEquals("CONFIRMED", context.getState().getName());

        context.getState().pickUp(context);
        assertEquals("ACTIVE", context.getState().getName());

        context.getState().returnVehicle(context);
        assertEquals("COMPLETED", context.getState().getName());
    }

    @Test
    void pendingCanBeCancelled() {
        StubContext context = new StubContext();
        context.getState().cancel(context);
        assertEquals("CANCELLED", context.getState().getName());
    }

    @Test
    void invalidTransitionsThrowInvalidReservationException() {
        StubContext context = new StubContext();
        assertThrows(InvalidReservationException.class, () -> context.getState().pickUp(context));

        context.getState().pay(context);
        assertThrows(InvalidReservationException.class, () -> context.getState().returnVehicle(context));

        context.getState().pickUp(context);
        assertThrows(InvalidReservationException.class, () -> context.getState().cancel(context));
    }
}
