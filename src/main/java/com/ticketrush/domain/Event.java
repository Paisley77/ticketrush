package com.ticketrush.domain;

import java.time.Instant;
import java.time.Clock;
import java.util.Objects;

public final class Event {
    private final EventId id;
    private final String title;
    private final Instant startsAt;
    private final int capacity;

    public Event(EventId id, String title, Instant startsAt, int capacity, Clock clock) {
        // Validate non-null object references
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.title = Objects.requireNonNull(title, "title cannot be null");
        this.startsAt = Objects.requireNonNull(startsAt, "startsAt cannot be null");
        Objects.requireNonNull(clock, "clock cannot be null");

        // Validate other rules
        if (title.isBlank())
            throw new IllegalArgumentException("title cannot be blank");
        if (!startsAt.isAfter(Instant.now(clock)))
            throw new IllegalArgumentException("startsAt must be in the future");
        if (capacity <= 0)
            throw new IllegalArgumentException("capacity must be strictly positive");

        this.capacity = capacity;
    }

    public EventId getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (!(other instanceof Event))
            return false;
        return Objects.equals(this.id, ((Event) other).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }
}
