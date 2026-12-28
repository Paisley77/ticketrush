# TicketRush — Week 3: Concurrency and Multithreading

**Status:** Complete
**Scope:** Standalone concurrency learning experiments, not yet integrated with the main TicketRush domain.

## Learning progress

| Lesson | Subject | Representative exercises |
|---|---|---|
| 3.1 | Basic thread operations, `start()`, `join()`, `Runnable` | `TicketRequestSimulator` |
| 3.2 | Java Memory Model, happens-before, visibility, `volatile`, race conditions | `VisibilityExperiment`, `CounterExperiment` |
| 3.3 | `synchronized`, intrinsic locks | `SynchronizedCounterExperiment`, `ConcurrentTicketSimulator` |
| 3.4 | `ReentrantLock`, `AtomicInteger`, CAS | `LockBasedTicketSimulator`, `AtomicTicketSimulator`, `TicketReservationStrategy`, `ConcurrencyComparison` |
| 3.5 | `ExecutorService`, thread pools, `Callable`, `Future`, virtual threads | `ExecutorReservationSimulator` |
| 3.6 | `CompletableFuture`, asynchronous pipelines, exception handling | `AsyncEventDashboard` |

## Standalone concurrency package graph

```mermaid
flowchart TB
    subgraph CON["com.ticketrush.concurrency"]
        direction TB

        subgraph STRATEGIES["Reservation synchronization"]
            IF["TicketReservationStrategy"]
            SY["ConcurrentTicketSimulator<br/>synchronized"]
            LK["LockBasedTicketSimulator<br/>ReentrantLock"]
            AT["AtomicTicketSimulator<br/>AtomicInteger + CAS"]
            SY -.->|implements| IF
            LK -.->|implements| IF
            AT -.->|implements| IF
        end

        subgraph EXPERIMENTS["Concurrency experiments"]
            direction TB
            TS["TicketRequestSimulator"]
            CE["CounterExperiment"]
            SC["SynchronizedCounterExperiment"]
            VE["VisibilityExperiment"]
            CC["ConcurrencyComparison"]
            ER["ExecutorReservationSimulator"]
            AD["AsyncEventDashboard"]
        end

        CC -->|compares| SY
        CC -->|compares| LK
        CC -->|compares| AT
        ER -->|uses| AT

        subgraph CONCEPTS["Key concepts"]
            direction LR
            TH["Thread<br/>Runnable, join"]
            VL["Volatile"]
            RC["Race Condition<br/>Atomicity"]
            EX["ExecutorService<br/>Future + Callable"]
            VT["Virtual Thread"]
            CF["CompletableFuture<br/>asynchronous pipelines"]
        end

        TS -.->|demonstrates| TH
        VE -.->|demonstrates| VL
        CE -.->|demonstrates| RC 
        SC -.->|demonstrates| RC
        ER -.->|demonstrates| EX
        ER -.->|demonstrates| VT
        AD -.->|demonstrates| CF
    end

    classDef interface fill:#dce9fa,stroke:#5885b7,color:#18334e
    classDef implementation fill:#dff2e9,stroke:#469778,color:#194839
    classDef experiment fill:#f4ead9,stroke:#c29553,color:#553b19
    classDef concept fill:#eee5f7,stroke:#9c76b7,color:#47335f
    class IF interface
    class SY,LK,AT implementation
    class TS,CE,SC,VE,CC,ER,AD experiment
    class EX,CF,TH,VL,RC,VT concept
```

## Key takeaways

1. Synchronization must preserve business invariants, not just atomic individual operations.
2. `ReentrantLock` offers additional lock acquisition capabilities; CAS supports atomic conditional state changes.
3. Executors separate task submission from thread management; futures return results and propagate failures.
4. Virtual threads support scalable blocking workloads but do not multiply database capacity.
5. `thenApply()` transforms values, `thenCompose()` chains dependent stages, `thenCombine()` combines independent results.
6. `exceptionally()`, `handle()`, and `whenComplete()` have different recovery and observation semantics.
7. The main TicketRush service will ultimately need database-level correctness across application instances, not just in-process synchronization.
