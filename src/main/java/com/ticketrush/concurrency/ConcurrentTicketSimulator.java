package com.ticketrush.concurrency;

import java.util.List;
import java.util.ArrayList;

public class ConcurrentTicketSimulator {
    private int availableTickets;

    private static class SuccessCounter {
        private int successes = 0;

        public synchronized void recordSuccesses() {
            successes++;
        }

        public synchronized int getSuccesses() {
            return successes;
        }
    }

    public ConcurrentTicketSimulator(int availableTickets) {
        if (availableTickets < 0)
            throw new IllegalArgumentException("Tickets cannot be negative");
        this.availableTickets = availableTickets;
    }

    public synchronized boolean reserve() {
        if (availableTickets > 0) {
            availableTickets--;
            return true;
        }
        return false;
    }

    public synchronized int getAvailableTickets() {
        return this.availableTickets;
    }

    public static void main(String[] args) throws InterruptedException {
        int initialTickets = 5;
        ConcurrentTicketSimulator simulator = new ConcurrentTicketSimulator(initialTickets);
        SuccessCounter counter = new SuccessCounter();
        System.out.println("Initial tickets: " + initialTickets);
        List<Thread> workers = new ArrayList<>();
        for (int i = 0; i < 10; ++i) {
            Thread worker = new Thread(
                    () -> {
                        if (simulator.reserve()) {
                            counter.recordSuccesses();
                        }
                    },
                    "customer-" + (i + 1));
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers)
            worker.join();
        System.out.println("Successful reservations: " + counter.getSuccesses());
        System.out.println("Failed reservations: " + (10 - counter.getSuccesses()));
        System.out.println("Final ticket count: " + simulator.getAvailableTickets());
    }
}
