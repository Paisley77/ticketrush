package com.ticketrush.concurrency;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.List;
import java.util.ArrayList;

public class ConcurrencyComparison {
    private static final int INITIAL_TICKETS = 5;
    private static final int CUSTOMER_COUNT = 10;

    private static void run(
            String strategyName,
            TicketReservationStrategy simulator) throws InterruptedException {
        AtomicInteger successCounter = new AtomicInteger(0);
        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < CUSTOMER_COUNT; ++i) {
            Thread worker = new Thread(
                    () -> {
                        if (simulator.reserve())
                            successCounter.incrementAndGet();
                    },
                    "customer-" + (i + 1));
            workers.add(worker);
        }
        for (Thread worker : workers) {
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }

        int successes = successCounter.get();
        int failures = CUSTOMER_COUNT - successes;
        System.out.println();
        System.out.println("=".repeat(5) + " " + strategyName + "=".repeat(5));
        System.out.println("Successful reservations: " + successes);
        System.out.println("Failed reservations: " + failures);
        System.out.println("Remaining tickets: " + simulator.getAvailableTickets());
    }

    public static void main(String[] args) throws InterruptedException {
        run("synchronized", new ConcurrentTicketSimulator(INITIAL_TICKETS));
        run("ReentrantLock", new LockBasedTicketSimulator(INITIAL_TICKETS));
        run("AtomicInteger CAS", new AtomicTicketSimulator(INITIAL_TICKETS));
    }
}
