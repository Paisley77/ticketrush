package com.ticketrush.domain;

import java.util.Objects;

public final class TicketInventory {
    private final EventId eventId;
    private final int capacity;
    private int held;

    public TicketInventory(Event event) {
        Objects.requireNonNull(event, "event cannot be null");
        this.eventId = event.getId();
        this.capacity = event.getCapacity();
        this.held = 0;
    }

    public EventId getEventId() {
        return eventId;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getHeld() {
        return held;
    }

    public int getAvailable() {
        return capacity - held;
    }

    public void hold(TicketQuantity quantity) {
        Objects.requireNonNull(quantity, "quantity object cannot be null");
        if (quantity.value() == 0)
            throw new IllegalArgumentException("Requested ticket number must be positive");
        if (quantity.value() > getAvailable())
            throw new IllegalStateException("Requested ticket quantity exceeds capacity");
        held += quantity.value();
    }

    public void release(TicketQuantity quantity) {
        Objects.requireNonNull(quantity, "quantity object cannot be null");
        if (quantity.value() == 0)
            throw new IllegalArgumentException("released ticket number must be positive");
        if (quantity.value() > held)
            throw new IllegalStateException("released ticket exceeds currently held quantity");
        held -= quantity.value();
    }
}
