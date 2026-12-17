package com.ticketrush.service;

import com.ticketrush.repository.InMemoryEventRepository;
import com.ticketrush.domain.Event;
import com.ticketrush.domain.EventId;

import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Comparator;
import java.util.Collections;
import java.util.Optional;

import java.time.Instant;

public final class EventCatalogQueries {
    private final InMemoryEventRepository repository;

    private static final Comparator<Event> BY_ID = Comparator.comparing(event -> event.getId().value());

    private static final Comparator<Event> CHRONOLOGICAL = Comparator.comparing(Event::getStartsAt)
            .thenComparing(BY_ID);

    private static final Comparator<Event> CAPACITY_DESCENDING = Comparator.comparingInt(Event::getCapacity).reversed()
            .thenComparing(CHRONOLOGICAL);

    public EventCatalogQueries(InMemoryEventRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repository cannot be null");
    }

    public List<Event> findChronologically() {
        // Wrap the unmodifiable List.copyOf() object returned by findAll in a new List
        // Then the new List object can be modified
        List<Event> sorted = new ArrayList<>(repository.findAll());
        sorted.sort(CHRONOLOGICAL);
        // Returns a read-only wrapper backed by the List object sorted
        return Collections.unmodifiableList(sorted);
    }

    public List<Event> findByCapacityDescending() {
        List<Event> sorted = new ArrayList<>(repository.findAll());
        sorted.sort(CAPACITY_DESCENDING);
        return Collections.unmodifiableList(sorted);
    }

    public Set<String> uniqueTitles() {
        // HashSet uses String.hashCode() and String.equals()
        // to eliminate duplicate titles (case-sensitive).
        Set<String> titles = new HashSet<>();
        for (Event event : repository.findAll()) {
            titles.add(event.getTitle());
        }
        return Collections.unmodifiableSet(titles);
    }

    public NavigableMap<Instant, List<Event>> groupByStartTime() {
        NavigableMap<Instant, List<Event>> schedule = new TreeMap<>();
        for (Event event : repository.findAll()) {
            schedule.computeIfAbsent(event.getStartsAt(), k -> new ArrayList<>())
                    .add(event);
        }
        schedule.replaceAll((time, group) -> {
            group.sort(BY_ID);
            return List.copyOf(group);
        });
        return Collections.unmodifiableNavigableMap(schedule);
    }

    public List<Event> findUpcomingWithMinCapacity(
            Instant cutoff,
            int minCapacity) {
        // Event start time must be strictly after cutoff
        // Event capacity must be at least minCapacity
        Objects.requireNonNull(cutoff, "cutoff time cannot be null");
        if (minCapacity < 1)
            throw new IllegalArgumentException("minCapacity should be at least 1");
        return repository.findAll()
                .stream()
                .filter(
                        event -> (event.getStartsAt().isAfter(cutoff))
                                &&
                                (event.getCapacity() >= minCapacity))
                .sorted(CHRONOLOGICAL)
                .toList();
    }

    public Optional<String> findTitleById(EventId id) {
        Objects.requireNonNull(id, "Event ID cannot be null");
        // If findById returns Optional.empty(), map is skipped and the result remains
        // empty
        // If the lambda passed to map() returns null, then map returns Optional.empty()
        return repository.findById(id).map(Event::getTitle);
    }
}