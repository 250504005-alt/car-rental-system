# Car Rental System

A layered Java application developed for the **Software Design and Architecture** course, demonstrating domain modeling, architectural design decisions, and object-oriented design patterns.

## Overview

Car Rental System enables customers to search available vehicles by date range and vehicle category, create reservations with overlap prevention, complete simulated payments, pick up vehicles, and return them (including late return fee calculation). Administrators can manage vehicles, pricing, and reservations.

## Tech Stack & Tools

- **Language:** Java (JDK 17+)
- **Build & Dependency Management:** Apache Maven
- **IDE:** Apache NetBeans
- **Testing:** JUnit 5
- **Persistence:** Embedded H2 Database + JDBC (alongside in-memory repositories)
- **Version Control:** Git & GitHub

## Design Patterns

- **Strategy:** Dynamic pricing rules (`DailyPricingStrategy`, `WeeklyPricingStrategy`, `SeasonalPricingStrategy`, `LongTermDiscountPricingStrategy`).
- **State:** Reservation lifecycle and transition rules (`PENDING`, `CONFIRMED`, `ACTIVE`, `COMPLETED`, `CANCELLED`).
- **Factory Method:** Vehicle instantiation and category/custom rate creation (`VehicleFactory`).
- **Observer:** Decoupled reservation event notifications and audit logging (`ReservationEventPublisher`, `EmailNotifier`, `AuditLogger`).
- **Repository:** Storage abstraction with in-memory and JDBC implementations (`VehicleRepository`, `RentalRepository`).

## Prerequisites

- **JDK 17 or higher**
- **Apache Maven 3.8+** (or the Maven bundle included with Apache NetBeans)
- **Git**

## Setup, Build, Test & Run

1. **Clone the repository:**
   `git clone https://github.com/250504005-alt/car-rental-system.git`
   `cd car-rental-system`

2. **Compile and run all unit & integration tests:**
   `mvn clean test`
   All JUnit 5 tests should pass.

3. **Run the application:**
   - Open the project in **Apache NetBeans** (`File -> Open Project`), locate `Main.java`, right-click it, and select **Run File** (or run the project).
   - When using H2 persistence, the embedded database files are created automatically under `data/` on first run (ignored by Git).

## Project Structure

- `docs/`: Requirements (`FR`, `NFR`), business rules (`BR`), traceability matrix (`docs/traceability-matrix.md`), and project documentation.
- `docs/adr/`: Architecture Decision Records (`ADR`).
- `docs/diagrams/`: Diagram sources and exported visuals.
- `docs/report/`: Final project report.
- `src/main/java/com/carrental/`: Layered application source code (`model`, `service`, `repository`, `pricing`, `state`, `observer`, `factory`, `exception`, `ui`, `util`, and `Main.java`).
- `src/test/java/com/carrental/`: JUnit 5 unit, contract, state, conflict, business rule, and end-to-end flow tests.

## Contributing & Workflow

See `CONTRIBUTING.md` for branch, commit, and code review guidelines. Direct pushes to `main` are not used; changes are submitted via pull requests and reviewed by the teammate.
