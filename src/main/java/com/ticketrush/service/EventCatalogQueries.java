package com.ticketrush.service;

import com.ticketrush.repository.InMemoryEventRepository;
import com.ticketrush.domain.Event;
import com.ticketrush.domain.EventId;

import java.util.Objects;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.Comparator;
import java.util.Collections;
import java.util.stream.Collectors;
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

    /**
     * Sorts repository events by start time ascending. Breaks times using Event
     * Ids.
     * 
     * @return an unmodifiable view backed by the sorted list of events
     */
    public List<Event> findChronologically() {
        // Wrap the unmodifiable List.copyOf() object returned by findAll in a new List
        // Then the new List object can be modified
        List<Event> sorted = new ArrayList<>(repository.findAll());
        sorted.sort(CHRONOLOGICAL);
        // Returns a read-only wrapper backed by the List object sorted
        return Collections.unmodifiableList(sorted);
    }

    /**
     * Sorts repository events by capacity descending, breaks ties by start time and
     * ID.
     * 
     * @return an unmodifiable view of the sorted events
     */
    public List<Event> findByCapacityDescending() {
        List<Event> sorted = new ArrayList<>(repository.findAll());
        sorted.sort(CAPACITY_DESCENDING);
        return Collections.unmodifiableList(sorted);
    }

    /**
     * Extracts all distinct titles in current events and returns an unmodifiable
     * view of the set
     * 
     * @return an unmodifiable set containing the distinct titles
     */
    public Set<String> uniqueTitles() {
        // HashSet uses String.hashCode() and String.equals()
        // to eliminate duplicate titles (case-sensitive).

        return repository.findAll()
                .stream()
                .map(Event::getTitle)
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Groups the list of repository events by start time ascending, where each
     * group is sorted by ID.
     * 
     * @return an unmodifiable view of the map, where each nested list is
     *         unmodifiable
     */
    public NavigableMap<Instant, List<Event>> groupByStartTime() {
        NavigableMap<Instant, List<Event>> schedule = repository.findAll()
                .stream()
                .collect(
                        Collectors.groupingBy(
                                Event::getStartsAt,
                                TreeMap::new,
                                Collectors.collectingAndThen(
                                        Collectors.toList(),
                                        list -> {
                                            list.sort(BY_ID);
                                            return List.copyOf(list);
                                        })));
        return Collections.unmodifiableNavigableMap(schedule);
    }

    /**
     * Filters events to those starting strictly after a cutoff time and whose
     * capacity reaches a provided minimum threshold. Returning the events in
     * chronological order.
     * 
     * <p>
     * If the input list is empty, then an unmodifiable empty list is returned.
     * 
     * @param cutoff      the exclusive lower time bound; must not be null
     * @param minCapacity the inclusive lower capacity bound; must be at least 1
     * @return an unmodifiable list of filtered events sorted from earliest to
     *         latest
     * @throws NullPointerException     if {@code cutoff} is null
     * @throws IllegalArgumentException if {@code capacity} < 1
     */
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

    /**
     * Returns the title of the event with the supplied ID
     * 
     * <p>
     * If the ID corresponds to no existing event, returns Optional.empty()
     * 
     * @param id event ID
     * @return corresponding event title wrapped in Optional
     * @throws NullPointerException if {@code id} is null
     */
    public Optional<String> findTitleById(EventId id) {
        Objects.requireNonNull(id, "Event ID cannot be null");
        // If findById returns Optional.empty(), map is skipped and the result remains
        // empty
        // If the lambda passed to map() returns null, then map returns Optional.empty()
        return repository.findById(id).map(Event::getTitle);
    }

    /**
     * Maps each event title to the maximum capactiy among all events with that
     * title
     * 
     * @return an unmodifiable map in which each event title maps to the maximum
     *         capacity among all events with that title.
     */
    public Map<String, Integer> maxCapacityByTitle() {
        return repository.findAll()
                .stream()
                .collect(
                        Collectors.collectingAndThen(
                                Collectors.toMap(
                                        Event::getTitle,
                                        Event::getCapacity,
                                        Math::max),
                                Map::copyOf));
    }
}