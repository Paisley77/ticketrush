package com.ticketrush.concurrency;

import java.util.concurrent.atomic.AtomicInteger;

public class AtomicTicketSimulator implements TicketReservationStrategy {
    private final AtomicInteger availableTickets;

    public AtomicTicketSimulator(int initialTickets) {
        if (initialTickets < 0)
            throw new IllegalArgumentException("Initial tickets cannot be negative");
        availableTickets = new AtomicInteger(initialTickets);
    }

    @Override
    public boolean reserve() {
        while (true) {
            int current = availableTickets.get();
            if (current == 0)
                return false;
            if (availableTickets.compareAndSet(current, current - 1))
                return true;
        }
    }

    @Override
    public int getAvailableTickets() {
        return availableTickets.get();
    }
}
