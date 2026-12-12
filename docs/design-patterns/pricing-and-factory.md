# Design Patterns: Strategy & Factory

- **Date:** 2026-12-12
- **Status:** Accepted
- **Participants:** Tugbanur, Yagmursu

## 1. Strategy Pattern (Rental Pricing)

### Context
Rental pricing rules can vary by duration, discounts, or seasonal campaigns without changing `PricingService` or `Rental`.

### Decision
Define a `@FunctionalInterface` `PricingStrategy` (`calculate(Rental)`) with default helpers and concrete implementations (`DailyPricingStrategy`, `LongTermDiscountPricingStrategy`) injected into `PricingService`.

### Alternatives Considered & Rejected
- **Conditional branches inside `PricingService`:** Mixes pricing policy details into service orchestration and makes adding new rules require modifying existing service logic.

### Trade-offs
- Adds small strategy classes/lambdas, while keeping pricing rules modular and independently testable.

---

## 2. Factory Pattern (Vehicle Creation)

### Context
Creating `Vehicle` instances requires consistent validation, availability defaults, and category-based baseline rates (`ECONOMY`, `SEDAN`, `SUV`).

### Decision
Centralize vehicle creation in `VehicleFactory` (`createVehicle` and `createVehicleWithRate`) producing valid `Vehicle` domain objects.

### Alternatives Considered & Rejected
- **Constructing `Vehicle` with hardcoded rates directly across callers:** Duplicates rate defaults and spreads object-creation rules across layers.

### Trade-offs
- Adds a factory class alongside `VehicleType`, while keeping vehicle instantiation consistent and easy to extend.
