package com.ticketrush.domain;

import java.time.Instant;
import java.time.Clock;
import java.time.Duration;

import java.util.Objects;

public final class Reservation {
    private final ReservationId id;
    private final EventId eventId;
    private final CustomerId customerId;
    private final TicketQuantity quantity;
    private final Instant createdAt;
    private final Instant expiresAt;

    private ReservationStatus status;

    public Reservation(
            ReservationId id,
            ReservationRequest request,
            Clock clock,
            Duration holdDuration) {
        Objects.requireNonNull(id, "reservation id cannot be null");
        Objects.requireNonNull(request, "reservation request cannot be null");
        Objects.requireNonNull(clock, "clock cannot be null");
        Objects.requireNonNull(holdDuration, "hold duration cannot be null");

        if (!holdDuration.isPositive())
            throw new IllegalArgumentException("Hold duration must be strictly positive");

        this.id = id;

        this.eventId = request.eventId();
        this.customerId = request.customerId();
        this.quantity = request.quantity();

        this.createdAt = Instant.now(clock);
        this.expiresAt = createdAt.plus(holdDuration);

        this.status = ReservationStatus.HELD;
    }

    /*
     * TRANSITION RULES
     */
    public void confirm(Clock clock) {
        Objects.requireNonNull(clock, "clock cannot be null");
        boolean transitionFromTerminal = this.status != ReservationStatus.HELD;
        if (transitionFromTerminal)
            throw new IllegalStateException("Cannot confirm from current status " + this.status);
        boolean expired = !this.expiresAt.isAfter(Instant.now(clock));
        if (expired)
            throw new IllegalStateException("Reservation expired. ");
        this.status = ReservationStatus.CONFIRMED;
    }

    public void cancel() {
        if (this.status != ReservationStatus.HELD)
            throw new IllegalStateException("Cannot cancel from current status " + this.status);
        this.status = ReservationStatus.CANCELLED;
    }

    public void expire(Clock clock) {
        Objects.requireNonNull(clock, "clock cannot be null");
        boolean transitionFromTerminal = this.status != ReservationStatus.HELD;
        if (transitionFromTerminal)
            throw new IllegalStateException("Cannot expire from current status " + this.status);
        boolean expiresBeforeDeadline = this.expiresAt.isAfter(Instant.now(clock));
        if (expiresBeforeDeadline)
            throw new IllegalStateException("Cannot expire before deadline");
        this.status = ReservationStatus.EXPIRED;
    }

    /*
     * Accessors
     */
    public ReservationId getId() {
        return this.id;
    }

    public EventId getEventId() {
        return this.eventId;
    }

    public CustomerId getCustomerId() {
        return this.customerId;
    }

    public TicketQuantity getQuantity() {
        return this.quantity;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public Instant getExpiresAt() {
        return this.expiresAt;
    }

    public ReservationStatus getStatus() {
        return this.status;
    }

    /*
     * ID-based equality & hash code
     */

    @Override
    public boolean equals(Object other) {
        return other instanceof Reservation secondReservation && Objects.equals(this.id, secondReservation.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }
}
