package com.ticketrush.domain;

import java.util.Objects;

public record ReservationRequest(
        EventId eventId,
        CustomerId customerId,
        TicketQuantity quantity) {
    public ReservationRequest {
        Objects.requireNonNull(eventId, "Event ID cannot be null");
        Objects.requireNonNull(customerId, "Customer ID cannot be null");
        Objects.requireNonNull(quantity, "Ticket quantity cannot be null");
        if (quantity.value() <= 0)
            throw new IllegalArgumentException("Cannot reserve a nonpositive quantity");
    }
}
