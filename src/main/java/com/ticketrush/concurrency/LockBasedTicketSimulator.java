package com.ticketrush.concurrency;

import java.util.concurrent.locks.ReentrantLock;

public class LockBasedTicketSimulator implements TicketReservationStrategy {
    private int available;
    private final ReentrantLock lock = new ReentrantLock();

    public LockBasedTicketSimulator(int initialTickets) {
        if (initialTickets < 0)
            throw new IllegalArgumentException("Initial tickets cannot be negative");
        this.available = initialTickets;
    }

    @Override
    public boolean reserve() {
        lock.lock();
        try {
            if (available > 0) {
                available--;
                return true;
            }
            return false;
        } finally {
            // The finally block releases the lock even when return true or return false
            // executes. A finally block normally executes before control actually returns
            // to the caller.
            lock.unlock();
        }
    }

    @Override
    public int getAvailableTickets() {
        // By using a consistent lock protocol, the getter cannot read inventory
        // concurrently with a reservation's protected update.
        lock.lock();
        try {
            return available;
        } finally {
            lock.unlock();
        }
    }
}
