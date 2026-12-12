# Design Patterns: State & Observer

- **Date:** 2026-12-12
- **Status:** Accepted
- **Participants:** Tugbanur, Yagmursu

## 1. State Pattern (Reservation Lifecycle)

### Context
A reservation transitions across states (`Pending`, `Confirmed`, `Active`, `Completed`, `Cancelled`). Actions such as `pay()`, `pickUp()`, `returnVehicle()`, and `cancel()` behave differently depending on the current state, and invalid transitions must be rejected with `InvalidReservationException`.

### Decision
Encapsulate state-specific behavior behind a `ReservationState` interface/contract with concrete state classes (`PendingState`, `ConfirmedState`, `ActiveState`, `CompletedState`, `CancelledState`) managing allowed transitions on the reservation context.

### Alternatives Considered & Rejected
- **Large `if/else` or `switch` blocks on an enum:** Scatter state transition logic across methods, making it harder to enforce state invariants cleanly and extend states without modifying existing branches.

### Trade-offs
- Introduces multiple small state classes, increasing file count slightly in exchange for clear state isolation and easy unit testing per state.

---

## 2. Observer Pattern (Reservation Events)

### Context
When a reservation changes status (e.g., created, confirmed, picked up, returned, cancelled), multiple side effects may need to react—such as sending notifications or writing audit logs—without coupling core reservation state logic to specific notification or logging implementations.

### Decision
Define a `ReservationObserver` interface with a `ReservationEvent` payload/type and allow listeners (such as `AuditLogger` or notification handlers) to subscribe to reservation state events.

### Alternatives Considered & Rejected
- **Hardcoding calls directly inside reservation/service methods:** Tightly couples core domain/application flow to every side-effect implementation, making additions or tests more intrusive.

### Trade-offs
- Adds indirection and event subscription wiring, while keeping the reservation flow decoupled and extensible.
