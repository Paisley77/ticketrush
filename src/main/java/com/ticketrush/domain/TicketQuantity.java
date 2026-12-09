package com.ticketrush.domain;

public record TicketQuantity(int value) {
    public TicketQuantity {
        if (value < 0)
            throw new IllegalArgumentException("Ticket quantity must be nonnegative");
    }
}
