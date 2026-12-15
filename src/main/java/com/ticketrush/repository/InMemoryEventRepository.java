package com.ticketrush.repository;

import com.ticketrush.domain.EventId;
import com.ticketrush.domain.Event;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class InMemoryEventRepository implements EventFinder {
    private final Map<EventId, Event> events = new HashMap<>();

    public void save(Event event) {
        Objects.requireNonNull(event);
        Event previous = events.putIfAbsent(event.getId(), event);
        if (previous != null)
            throw new IllegalStateException("Event ID already exists.");
    }

    @Override
    public Optional<Event> findById(EventId id) {
        Objects.requireNonNull(id);
        return Optional.ofNullable(events.get(id));
    }

    public List<Event> findAll() {
        return List.copyOf(events.values());
    }

    public int size() {
        return events.size();
    }
}
