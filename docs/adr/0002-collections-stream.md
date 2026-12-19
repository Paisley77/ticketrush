# ADR 0002 — Collections, Streams, and Catalog Queries

- **Status:** Accepted for the Week 2 learning implementation
- **Scope:** TicketRush pure Java catalog queries
- **Related:** `EventCatalogQueries`, `InMemoryEventRepository` 

> This entry combines an architecture decision record with a technical learning journal, as part of the TicketRush project.

## Context

TicketRush needs read-only views of its in-memory event catalog. Consumers must be able to list events in a predictable order, filter on start time and capacity, group events, look up titles, and summarize capacities without changing repository state.

These requirements necessitate adding Java collections, comparators, Streams, `Optional`, and collectors while keeping business behavior explicit.

## Current Architecture
```mermaid
flowchart TB
    subgraph service["service/"]
        RS["ReservationService"]
        ECQ["EventCatalogQueries"]
    end

    subgraph repository["repository/"]
        EF["EventFinder"]
        F["Finder〈ID, ENTITY〉"]
        IER["InMemoryEventRepository"]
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

    RS -->|"accepts"| REQ
    RS -->|"returns"| RID

    EF -->|"extends"| F
    EF -.->|"typed by"| E
    EF -.->|"typed by"| EID
    IER -->|"implements"| EF
    IER -->|"stores"| E

    ECQ -->|"queries"| IER
    ECQ -->|"reads / sorts"| E
    ECQ -->|"looks up"| EID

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

## Decisions

1. **Give sorting an explicit contract.** Use a chronological comparator (start time ascending, UUID ascending for ties) and a capacity comparator (capacity descending, then chronological).
2. **Use a `TreeMap` for grouped start times.** `groupByStartTime()` returns `NavigableMap<Instant, List<Event>>`, so a generic `groupingBy()` without a map factory cannot satisfy the declared type and navigation/ordering contract.
3. **Sort within each start-time group.** Use `collectingAndThen(toList(), finisher)` to sort by event UUID and return an unmodifiable list.
4. **Protect the outer grouped map.** Return an unmodifiable navigable map after construction.
5. **Return unmodifiable query results.** Use `Stream.toList()`, `Collectors.toUnmodifiableSet()`, `List.copyOf()`, or `Map.copyOf()` where appropriate. An unmodifiable view is acceptable when no mutable alias escapes; a snapshot is more explicit for detached results.
6. **Resolve title collisions deliberately.** Use `toMap(Event::getTitle, Event::getCapacity, Math::max)` for maximum capacity.
7. **Keep event identity separate from title.** Title is a reporting/grouping key only; `EventId` remains the entity identifier.

## Concepts 

### Collections, equality, and guarantees

- `Set` removes duplicates according to equality;
- `HashMap` is not specified to provide an iteration order. `TreeMap` orders keys using natural order or an explicit comparator.
- `Collectors.toSet()` and two-argument `Collectors.toMap()` do not promise unmodifiable results.
- `Collectors.toUnmodifiableSet()` guarantees an unmodifiable result and rejects null elements.

### Comparator composition

A reusable order can be expressed as:

```java
private static final Comparator<Event> BY_ID =
        Comparator.comparing(event -> event.getId().value());

private static final Comparator<Event> CHRONOLOGICAL =
        Comparator.comparing(Event::getStartsAt)
                .thenComparing(BY_ID);

private static final Comparator<Event> CAPACITY_DESCENDING =
        Comparator.comparingInt(Event::getCapacity)
                .reversed()
                .thenComparing(CHRONOLOGICAL);
```

Tie-breaking by UUID avoids depending on unspecified source order when start times match.

### Streams

- **Intermediate operations** (`filter`, `map`, `sorted`, `distinct`) create a transformed stream description.
- **Terminal operations** (`toList`, `collect`, `findFirst`) cause pipeline evaluation or produce a result.
- `map(Event::getTitle)` transforms each event into a title.
- `filter(...)` keeps events satisfying a predicate.
- `sorted(comparator)` provides ordered results when a deterministic comparator is specified.
- Stream processing should not be confused with the iteration order of the final `Map`.

### Optional

`repository.findById(id).map(Event::getTitle)` converts `Optional<Event>` to `Optional<String>` without manually testing for absence. `Optional.map()` returns empty if the upstream optional is empty or the mapper returns null; the project domain prohibits null titles.

### Collector composition

`groupingBy(classifier, mapFactory, downstream)` controls grouping key, concrete map type, and group-specific reduction. `collectingAndThen(downstream, finisher)` performs a final transformation on each downstream result, such as sorting and copying a completed group.

`toMap(keyMapper, valueMapper, mergeFunction)` needs a merge rule when keys can repeat. Without a merge function, duplicate keys cause `IllegalStateException`.

For an order-independent maximum:

```java
Collectors.collectingAndThen(
        Collectors.toMap(
                Event::getTitle,
                Event::getCapacity,
                Math::max),
        Map::copyOf)
```

`Math::max` is associative and commutative, so the chosen capacity is independent of encounter order. First-wins or last-wins merge functions instead depend on encounter order when a defined order is relevant.

### Unmodifiable wrappers vs. snapshots

```java
Map<String, Integer> view = Collections.unmodifiableMap(original);
Map<String, Integer> snapshot = Map.copyOf(original);
```

The view reflects changes to `original`; a snapshot constructed from a mutable map does not. `Map.copyOf()` can reuse an already unmodifiable source. Neither API makes mutable *values* deeply immutable.

### Query behavior implemented

| Query | Core techniques |
| --- | --- |
| `findChronologically()` | Comparator chaining; sorting; unmodifiable result |
| `findByCapacityDescending()` | Reversed numeric comparator plus tie-breakers |
| `uniqueTitles()` | Mapping; set-based deduplication; unmodifiable set |
| `groupByStartTime()` | `groupingBy`; `TreeMap`; downstream finisher |
| `findUpcomingWithMinCapacity()` | Validation; `filter`; `sorted`; `toList` |
| `findTitleById()` | `Optional.map` |
| `maxCapacityByTitle()` | `toMap`; `Math::max`; `Map.copyOf` |

## Trade-offs and consequences

- **Predictability:** sorting guarantees are documented and tested instead of inferred from incidental repository order.
- **Encapsulation:** callers cannot mutate catalog query results through their returned collection interfaces.
- **Memory and work:** sorting and creating snapshots allocate additional memory; this is reasonable for the current in-memory scope.
- **No concurrency guarantee:** unmodifiable result collections do not make a mutable repository or inventory thread-safe. Concurrency is a next-stage concern.

## Testing strategy

**Testing completed:** Ran `mvn test`. All tests passed. 

## Follow-up

Next module: Java threads, visibility, atomicity, synchronization, concurrent reservations, and race-condition tests.