# TicketRush (ongoing...)

**TicketRush** is a Java-based event-ticket reservation system built as a hands-on software engineering project. Its goal is to support high-demand ticket releases while preserving inventory correctness, including when many customers try to reserve the last available tickets simultaneously.

The project is currently under development. I begin with a framework-independent domain model and in-memory persistence, then add concurrency controls, a web API, durable storage, and operational tooling in later stages.

## Current scope

At the end of Week 3, TicketRush is a **pure Java core library**, not yet a deployed ticket-booking application.

- Model events, strongly typed identifiers, ticket quantities, reservation requests, and reservation lifecycle concepts.
- Track held and available ticket inventory while enforcing single-threaded invariants.
- Store events in an in-memory repository.
- Query the event catalog using collections, comparators, Streams, `Optional`, and collectors.
- Verify domain and query behavior with JUnit tests.
- Standalone concurrency experiments simulate concurrent ticket reservation and asynchronous operations.

**Not yet implemented:** a complete reservation workflow, HTTP API, database persistence, payment processing, and thread-safe booking.

## Technologies

- Java 25
- Maven
- JUnit Jupiter
- Java standard library (Collections, Streams, `Optional`, time API)

No Spring Boot or external database dependency is involved at this stage.

## Getting started

Requirements: JDK 25 and Maven 3.x.

```bash
java -version
mvn -version
mvn clean test
```

Run these commands from the project root. Tests use a fixed `Clock` where time-dependent domain validation is involved.

## Project layout

```text
ticketrush/
├── pom.xml
├── README.md
├── docs/
│   ├── adr/
│   │   └── 0001-domain-model.md
│   │   └── 0002-collections-stream.md
│   └── diagrams/
│   │   └── ticketrush-framework-0001.md
│   │   └── ticketrush-framework-0002.md
│   └── performance/gc
└── src/
    ├── main/java/com/ticketrush/
    │   ├── domain/
    │   │   ├── Event.java
    │   │   ├── EventId.java
    │   │   ├── CustomerId.java
    │   │   ├── ReservationId.java
    │   │   ├── Reservation.java
    │   │   ├── ReservationRequest.java
    │   │   ├── ReservationStatus.java
    │   │   ├── TicketQuantity.java
    │   │   └── TicketInventory.java
    │   ├── repository/
    │   │   ├── Finder.java
    │   │   ├── EventFinder.java
    │   │   └── InMemoryEventRepository.java
    │   ├── service/
    │   │   ├── ReservationService.java
    │   │   └── EventCatalogQueries.java
    │   ├── concurrency/
    └── test/java/com/ticketrush/
        ├── domain/
        ├── repository/
        └── service/
```

### Package responsibilities

| Package | Responsibility |
| --- | --- |
| `domain` | Business identities, entities, requests, states, inventory rules, and validation. |
| `repository` | Generic lookup contract and in-memory event storage. |
| `service` | Reservation API contract and read-only catalog query operations. |
| `concurrency` | Standalone concurrency experiments to serve as artifacts for later work

## Architecture and design notes

- [Week 2 ADR and learning journal](docs/adr/0002-collections-stream.md)
- [Mermaid component diagram](docs/diagrams/ticketrush-framework-0002.mmd)

The domain and repository abstractions remain independent of Spring. The catalog reads repository data into result collections; callers should not be able to mutate query results through returned collection APIs.

## Testing 

```bash
mvn clean test
```

## Roadmap

1. **Week 1:** domain modeling, identifiers, generics, reservation and inventory contracts.
2. **Week 2:** collections, comparators, Streams, `Optional`, collectors, catalog queries.
3. **Week 3:** threads, Java Memory Model, synchronization, concurrent ticket-drop simulation.
4. **Week 4:** JVM internals, Heap vs stack, GC, G1/ZGC concepts, class loading, JIT, memory leaks, profiling, Java Flight Recorder, JMH
4. **Later:** Spring Boot, REST, PostgreSQL, reservation transactions, security, messaging, testing, deployment.