# ADR 0001: Separating Reservation Lifecycle from Ticket Inventory

**Status:** Accepted (initial domain design)
**Project:** TicketRush
**Scope:** Core Java domain model

## 1. Context

TicketRush is an event-ticketing platform where customers reserve tickets for upcoming events.

Two important business concerns must be managed:

* **Ticket inventory:** Tracks event capacity, currently held tickets, and remaining availability.
* **Reservation lifecycle:** Tracks individual reservations and enforces valid transitions between `HELD`, `CONFIRMED`, `CANCELLED`, and `EXPIRED`.

Although these concerns are related, they have different responsibilities and business rules.

## 2. Decision

### Domain Model Diagram 
```mermaid

flowchart TB
    subgraph service["service/"]
        RS["ReservationService"]
    end

    subgraph repository["repository/"]
        EF["EventFinder"]
        F["Finder〈ID, ENTITY〉"]
    end

    subgraph domain["domain/"]
        R["Reservation"]
        I["TicketInventory"]
        E["Event"]
        REQ["ReservationRequest"]
        ST["ReservationStatus"]
        RID["ReservationId"]
        EID["EventId"]
        CID["CustomerId"]
        Q["TicketQuantity"]
    end

    subgraph utility["util/"]
        U["GenericsExperiment"]
    end

    RS -->|"accepts"| REQ
    RS -->|"returns"| RID
    EF -->|"extends"| F
    EF -.-> E
    EF -.-> EID
    R --> ST
    R --> RID
    R -.->|"constructed from"| REQ
    I -.->|"constructed from"| E
    I --> Q
    E --> EID
    REQ --> EID
    REQ --> CID
    REQ --> Q
```

We separate these concerns into two independent domain classes:

**`TicketInventory`**

* Maintains the event's total capacity and held-ticket count.
* Provides `hold()` and `release()` operations.
* Enforces inventory constraints and rejects invalid operations.

**`Reservation`**

* Represents an individual customer's ticket reservation.
* Stores reservation identity, associated event, customer, quantity, and expiration timestamps.
* Enforces valid state transitions through `confirm()`, `cancel()`, and `expire()`.

The classes do not directly invoke each other's methods.

A future `ReservationService` implementation will coordinate their operations.

## 3. Alternatives Considered

**Alternative A: Combine inventory and reservation logic into one class.**

This could simplify some operations initially but would couple event-wide inventory management with individual reservation lifecycles.

**Alternative B: Let Reservation directly modify TicketInventory.**

This could simplify cancellation and expiration workflows, but would introduce tighter coupling between domain objects and make persistence and transaction coordination harder to manage.

## 4. Consequences

**Advantages**

* Clear separation of responsibilities.
* Easier unit testing.
* Business rules remain independent of frameworks and databases.
* Domain classes can evolve without unnecessary dependencies on one another.

**Limitations**

* Reservation state changes and inventory updates are not currently atomic.
* Concurrent operations are not guaranteed to be thread-safe.
* Inventory tracks aggregate holds rather than individual reservation ownership.
* Confirmed ticket sales are not yet represented separately from temporary holds.
* All application state is currently stored in memory.

## 5. Future Work

As TicketRush evolves, we plan to:

1. Implement `ReservationService` to coordinate reservations and inventory changes.
2. Introduce reservation-aware inventory accounting.
3. Add concurrency control and prevent overselling.
4. Persist reservations and inventory using PostgreSQL.
5. Use database transactions to preserve consistency across related updates.
6. Add automated integration and concurrency tests to verify these guarantees.

## 6. Rationale

The initial design prioritizes clarity, testability, and separation of responsibilities while allowing future improvements in consistency, concurrency, and persistence.

This is a deliberate starting point rather than a complete production architecture.
