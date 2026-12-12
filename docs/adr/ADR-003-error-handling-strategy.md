# ADR-003: Error Handling Strategy

- **Date:** 2026-12-12
- **Status:** Accepted
- **Participants:** Tugbanur, Yagmursu

## Context
The Car Rental System enforces domain and business rules such as preventing double-bookings, validating date ranges, checking customer eligibility, and restricting invalid reservation state transitions (`UC-01` through `UC-05`). Relying solely on generic Java exceptions (`IllegalArgumentException`, `IllegalStateException`) makes it difficult for the Service and UI layers to distinguish between technical errors and domain-specific business rule violations.

## Decision
- **Unchecked Domain Exception Hierarchy:** Define an abstract base class `DomainException` extending `RuntimeException` inside `com.carrental.exception`.
- **Specific Business Exceptions:**
  - `VehicleNotAvailableException`: Thrown when a requested vehicle is already booked for an overlapping period or is not in an available state (`UC-02` A1).
  - `InvalidReservationException`: Thrown when reservation parameters are invalid (e.g., invalid dates, ineligible customer) or when a disallowed state transition is attempted (`UC-02` A2, `UC-03` A2, `UC-04` A2, `UC-05` A1).
- **Layer Responsibilities:**
  - **Model & State:** Validate invariants and state transitions; throw domain exceptions on violation.
  - **Service:** Enforce cross-entity business rules (e.g., date overlap checks) and throw specific domain exceptions.
  - **Repository:** Propagate data-access errors clearly without swallowing exceptions.
  - **UI (`Main` / Console):** Catch `DomainException` at the boundary and display user-friendly error messages without terminating the application abruptly.

## Consequences
- Business rule failures are explicit, self-documenting, and easy to assert in JUnit 5 tests (`assertThrows`).
- Service method signatures remain clean without checked-exception clutter while preserving strict architectural boundaries.
