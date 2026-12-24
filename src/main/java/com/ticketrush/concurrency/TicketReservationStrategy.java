package com.ticketrush.concurrency;

public interface TicketReservationStrategy {
    boolean reserve();

    int getAvailableTickets();
}
