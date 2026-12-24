package com.ticketrush.concurrency;

public class ConcurrentTicketSimulator implements TicketReservationStrategy {
    private int availableTickets;

    public ConcurrentTicketSimulator(int availableTickets) {
        if (availableTickets < 0)
            throw new IllegalArgumentException("Tickets cannot be negative");
        this.availableTickets = availableTickets;
    }

    @Override
    public synchronized boolean reserve() {
        if (availableTickets > 0) {
            availableTickets--;
            return true;
        }
        return false;
    }

    @Override
    public synchronized int getAvailableTickets() {
        return this.availableTickets;
    }
}
