package com.ticketrush.service;

import com.ticketrush.domain.EventId;
import com.ticketrush.domain.Event;
import com.ticketrush.repository.InMemoryEventRepository;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.ZoneOffset;
import java.time.Instant;
import java.time.Duration;

import java.util.List;
import java.util.Set;
import java.util.NavigableMap;
import java.util.Map;
import java.util.UUID;
import java.util.Collection;
import java.util.Optional;

class EventCatalogQueriesTest {
    private static final String NOWSTR = "2026-01-01T00:00:00Z";
    private static final Instant NOW = Instant.parse(NOWSTR);
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final Instant FUTURE = NOW.plus(Duration.ofDays(19));

    /* Helpers */

    private Event createRandomEvent() {
        return new Event(new EventId(new UUID(0L, 1L)), "Jazz", FUTURE, 10, CLOCK);
    }

    private Event createEvent(long id, String title, Instant startsAt, int capacity) {
        return new Event(
                new EventId(new UUID(0L, id)),
                title,
                startsAt,
                capacity,
                CLOCK);
    }

    private InMemoryEventRepository repositoryWith(Event... events) {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        for (Event event : events)
            repository.save(event);
        return repository;
    }

    private <T> void assertUnmodifiable(Collection<T> collection, T element) {
        assertThrows(
                UnsupportedOperationException.class,
                () -> collection.add(element));
        assertThrows(
                UnsupportedOperationException.class,
                collection::clear);
    }

    /* Tests */

    @Test
    void findChronologicallySortsEventsByStartTimeAscending() {
        Instant early = NOW.plus(Duration.ofDays(3));
        Instant middle = NOW.plus(Duration.ofDays(20));
        Instant late = NOW.plus(Duration.ofDays(50));

        Event e1 = createEvent(3, "Jazz", early, 100);
        Event e2 = createEvent(1, "Classic", middle, 100);
        Event e3 = createEvent(2, "Pop", late, 100);

        InMemoryEventRepository repository = repositoryWith(e3, e1, e2);

        EventCatalogQueries queries = new EventCatalogQueries(repository);

        List<Event> actual = queries.findChronologically();

        assertEquals(List.of(e1, e2, e3), actual);

        assertUnmodifiable(actual, createRandomEvent());
    }

    @Test
    void findChronologicallySortsEqualStartTimeById() {
        Event e1 = createEvent(15, "Jazz", FUTURE, 100);
        Event e2 = createEvent(16, "Jazz", FUTURE, 100);

        InMemoryEventRepository repository = repositoryWith(e2, e1);

        EventCatalogQueries queries = new EventCatalogQueries(repository);

        List<Event> actual = queries.findChronologically();

        assertEquals(List.of(e1, e2), actual);

        assertUnmodifiable(actual, createRandomEvent());
    }

    @Test
    void chronologicalResultIsIndependentOfLaterRepositoryChanges() {
        Event e1 = createEvent(
                1, "Jazz", FUTURE, 100);

        Event e2 = createEvent(
                2, "Rock", FUTURE.plus(Duration.ofDays(1)), 100);

        InMemoryEventRepository repository = repositoryWith(e1);

        EventCatalogQueries queries = new EventCatalogQueries(repository);

        List<Event> snapshot = queries.findChronologically();

        repository.save(e2);

        assertEquals(List.of(e1), snapshot);
        assertEquals(List.of(e1, e2), queries.findChronologically());
    }

    @Test
    void findByCapacityDescendingSortsEventsByCapacityDescending() {
        // Use different start times as confounding factors
        Instant early = NOW.plus(Duration.ofDays(3));
        Instant middle = NOW.plus(Duration.ofDays(20));
        Instant late = NOW.plus(Duration.ofDays(50));

        // Chronological order: e2, e3, e1
        // Capacity descending: e1, e2, e3
        Event e1 = createEvent(1, "Jazz", late, 300);
        Event e2 = createEvent(2, "Pop", early, 200);
        Event e3 = createEvent(3, "Rock", middle, 100);

        InMemoryEventRepository repository = repositoryWith(e3, e1, e2);

        EventCatalogQueries queries = new EventCatalogQueries(repository);
        List<Event> actual = queries.findByCapacityDescending();

        assertEquals(List.of(e1, e2, e3), actual);

        assertUnmodifiable(actual, createRandomEvent());
    }

    @Test
    void findByCapacityDescendingSortsEqualCapacityByStartTime() {
        int capacity = 170;
        Event early = createEvent(1, "Jazz", NOW.plus(Duration.ofDays(10)), capacity);
        Event late = createEvent(2, "Jazz", NOW.plus(Duration.ofDays(30)), capacity);

        InMemoryEventRepository repository = repositoryWith(late, early);

        EventCatalogQueries queries = new EventCatalogQueries(repository);
        List<Event> actual = queries.findByCapacityDescending();

        assertEquals(List.of(early, late), actual);

        assertUnmodifiable(actual, createRandomEvent());
    }

    @Test
    void findByCapacityDescendingSortsEqualCapacityAndStartTimeById() {
        int capacity = 150;
        Event e1 = createEvent(15, "Jazz", FUTURE, capacity);
        Event e2 = createEvent(16, "Pop", FUTURE, capacity);

        InMemoryEventRepository repository = repositoryWith(e2, e1);

        EventCatalogQueries queries = new EventCatalogQueries(repository);
        List<Event> actual = queries.findByCapacityDescending();

        assertEquals(List.of(e1, e2), actual);

        assertUnmodifiable(actual, createRandomEvent());
    }

    @Test
    void uniqueTitlesEliminatesDuplicateTitles() {
        String title = "Repeat";
        Event e1 = createEvent(1, title, FUTURE, 10);
        Event e2 = createEvent(2, title, FUTURE, 20);
        InMemoryEventRepository repository = repositoryWith(e1, e2);
        assertEquals(2, repository.size());

        EventCatalogQueries queries = new EventCatalogQueries(repository);
        Set<String> actual = queries.uniqueTitles();
        assertEquals(Set.of(title), actual);

        assertUnmodifiable(actual, "New title");
    }

    @Test
    void uniqueTitlesCaseSensitive() {
        String lowercase = "jazz";
        String uppercase = "JAZZ";
        String capitalized = "Jazz";
        String mixed = "jaZz";
        Set<String> titles = Set.of(lowercase, uppercase, capitalized, mixed);

        InMemoryEventRepository repository = new InMemoryEventRepository();
        long id = 1;
        for (String title : titles)
            repository.save(
                    createEvent(id++, title, FUTURE, 100));

        assertEquals(4, repository.size());

        EventCatalogQueries queries = new EventCatalogQueries(repository);
        Set<String> actual = queries.uniqueTitles();
        assertEquals(titles, actual);

        assertUnmodifiable(actual, "New title");
    }

    @Test
    void groupByStartTimeGroupsMultipleEventsByStartTime() {
        Instant early = NOW.plus(Duration.ofDays(10));
        Instant middle = NOW.plus(Duration.ofDays(20));
        Instant late = NOW.plus(Duration.ofDays(30));

        Event e1 = createEvent(1, "Jazz", early, 100);
        Event e2 = createEvent(2, "Rock", early, 100);
        Event e3 = createEvent(3, "Pop", middle, 100);
        Event e4 = createEvent(4, "Jazz", late, 100);
        Event e5 = createEvent(5, "Rock", late, 100);
        Event e6 = createEvent(6, "Pop", late, 100);

        InMemoryEventRepository repository = repositoryWith(
                e6, e3, e2, e5, e1, e4);

        EventCatalogQueries queries = new EventCatalogQueries(repository);

        NavigableMap<Instant, List<Event>> actual = queries.groupByStartTime();

        assertEquals(
                Map.of(
                        early, List.of(e1, e2),
                        middle, List.of(e3),
                        late, List.of(e4, e5, e6)),
                actual);

        assertEquals(
                List.of(early, middle, late),
                List.copyOf(actual.keySet()));

        assertThrows(
                UnsupportedOperationException.class,
                () -> actual.put(FUTURE, List.of(e1)));

        actual.values().forEach(
                group -> assertUnmodifiable(group, createRandomEvent()));
    }

    @Test
    void emptyResultFromEmptyRepository() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        EventCatalogQueries queries = new EventCatalogQueries(repository);
        assertEquals(0, repository.size());
        assertTrue(queries.findChronologically().isEmpty());
        assertTrue(queries.findByCapacityDescending().isEmpty());
        assertTrue(queries.uniqueTitles().isEmpty());
        assertTrue(queries.groupByStartTime().isEmpty());
    }

    @Test
    void findUpcomingWithMinCapacityReturnsExactlyMatchingEvents() {
        Instant cutoff = NOW.plus(Duration.ofDays(10));
        Instant early = NOW.plus(Duration.ofDays(5));
        Instant late = NOW.plus(Duration.ofDays(20));
        int minCapacity = 50;
        int smallCapacity = 20;
        int largeCapacity = 100;

        // Create two events that satisfy neither requirement
        Event e1 = createEvent(1, "Event 01", early, smallCapacity);
        Event e2 = createEvent(2, "Event 02", cutoff, smallCapacity);

        // Create one event that satisfies only start time requirement
        Event e3 = createEvent(3, "Event 03", late, smallCapacity);

        // Create one event that satisfies only capacity requirement
        Event e4 = createEvent(4, "Event 04", early, largeCapacity);

        // Create two events that satisfy both requirements
        Event e5 = createEvent(5, "Event 05", late, minCapacity);
        Event e6 = createEvent(6, "Event 06", late, largeCapacity);

        InMemoryEventRepository repository = repositoryWith(e3, e6, e2, e5, e1, e4);

        EventCatalogQueries queries = new EventCatalogQueries(repository);

        List<Event> actual = queries.findUpcomingWithMinCapacity(cutoff, minCapacity);

        assertEquals(List.of(e5, e6), actual);

        assertUnmodifiable(actual, createRandomEvent());
    }

    @Test
    void findUpcomingWithMinCapacitySortsByStartTime() {
        Instant cutoff = NOW.plus(Duration.ofDays(5));
        Instant early = NOW.plus(Duration.ofDays(10));
        Instant late = NOW.plus(Duration.ofDays(20));
        int minCapacity = 50;

        Event e1 = createEvent(1, "Jazz", late, minCapacity);
        Event e2 = createEvent(2, "Poker", early, minCapacity);

        InMemoryEventRepository repository = repositoryWith(e1, e2);
        EventCatalogQueries queries = new EventCatalogQueries(repository);

        List<Event> actual = queries.findUpcomingWithMinCapacity(cutoff, minCapacity);

        assertEquals(List.of(e2, e1), actual);
    }

    @Test
    void findUpcomingWithMinCapacitySortsEqualStartTimeById() {
        Instant cutoff = NOW.plus(Duration.ofDays(5));
        Instant startTime = NOW.plus(Duration.ofDays(10));
        int minCapacity = 50;

        Event e1 = createEvent(16, "Jazz", startTime, minCapacity);
        Event e2 = createEvent(15, "Poker", startTime, minCapacity);

        InMemoryEventRepository repository = repositoryWith(e1, e2);
        EventCatalogQueries queries = new EventCatalogQueries(repository);

        List<Event> actual = queries.findUpcomingWithMinCapacity(cutoff, minCapacity);

        assertEquals(List.of(e2, e1), actual);
    }

    @Test
    void findUpcomingWithMinCapacityCutoffExclusive() {
        Instant cutoff = NOW.plus(Duration.ofDays(5));
        Instant startTime = NOW.plus(Duration.ofDays(10));
        int minCapacity = 50;

        Event e1 = createEvent(1, "Jazz", cutoff, minCapacity);
        Event e2 = createEvent(2, "Poker", startTime, minCapacity);

        InMemoryEventRepository repository = repositoryWith(e1, e2);
        EventCatalogQueries queries = new EventCatalogQueries(repository);

        List<Event> actual = queries.findUpcomingWithMinCapacity(cutoff, minCapacity);

        assertEquals(List.of(e2), actual);
    }

    @Test
    void findUpcomingWithMinCapacityMinCapacityInclusive() {
        Instant cutoff = NOW.plus(Duration.ofDays(5));
        Instant startTime = NOW.plus(Duration.ofDays(10));
        int minCapacity = 50;

        Event e1 = createEvent(1, "Jazz", startTime, minCapacity - 1);
        Event e2 = createEvent(2, "Pop", startTime, minCapacity);
        Event e3 = createEvent(3, "Classical", startTime, minCapacity + 10);

        InMemoryEventRepository repository = repositoryWith(e1, e2, e3);
        EventCatalogQueries queries = new EventCatalogQueries(repository);

        List<Event> actual = queries.findUpcomingWithMinCapacity(cutoff, minCapacity);

        assertEquals(List.of(e2, e3), actual);
    }

    @Test
    void findUpcomingWithMinCapacityEmptyMatchesReturnsEmptyList() {
        Instant cutoff = NOW.plus(Duration.ofDays(5));
        Instant startTime = NOW.plus(Duration.ofDays(10));
        int minCapacity = 50;

        Event e1 = createEvent(1, "Jazz", cutoff, minCapacity);
        Event e2 = createEvent(2, "Pop", startTime, minCapacity - 10);

        InMemoryEventRepository repository = repositoryWith(e1, e2);
        EventCatalogQueries queries = new EventCatalogQueries(repository);

        List<Event> actual = queries.findUpcomingWithMinCapacity(cutoff, minCapacity);

        assertTrue(actual.isEmpty());
    }

    @Test
    void findUpcomingWithMinCapacityRejectsNullCutoff() {
        Instant startTime = NOW.plus(Duration.ofDays(10));
        int minCapacity = 50;

        Event e1 = createEvent(1, "Jazz", startTime, minCapacity);

        InMemoryEventRepository repository = repositoryWith(e1);
        EventCatalogQueries queries = new EventCatalogQueries(repository);

        assertThrows(
                NullPointerException.class,
                () -> queries.findUpcomingWithMinCapacity(null, minCapacity));
    }

    @Test
    void findUpcomingWithMinCapacityRejectsInvalidMinCapacity() {
        Instant cutoff = NOW.plus(Duration.ofDays(5));
        EventCatalogQueries queries = new EventCatalogQueries(new InMemoryEventRepository());

        assertThrows(
                IllegalArgumentException.class,
                () -> queries.findUpcomingWithMinCapacity(cutoff, 0));

        assertThrows(
                IllegalArgumentException.class,
                () -> queries.findUpcomingWithMinCapacity(cutoff, -1));
    }

    @Test
    void findTitleByIdReturnsTitleForExistingEventId() {
        Event event = createEvent(1, "Jazz", FUTURE, 10);
        EventCatalogQueries queries = new EventCatalogQueries(repositoryWith(event));
        assertEquals(Optional.of("Jazz"), queries.findTitleById(event.getId()));
    }

    @Test
    void findTitleByIdReturnsEmptyForUnknownEventId() {
        Event event = createEvent(1, "Jazz", FUTURE, 10);
        EventCatalogQueries queries = new EventCatalogQueries(repositoryWith(event));
        UUID unknUuid = new UUID(0L, 2L);
        assertEquals(Optional.empty(), queries.findTitleById(new EventId(unknUuid)));
    }

    @Test
    void findTitleByIdRejectsNullEventId() {
        EventCatalogQueries queries = new EventCatalogQueries(new InMemoryEventRepository());
        assertThrows(
                NullPointerException.class,
                () -> queries.findTitleById(null));
    }

    @Test
    void maxCapacityByTitleHandlesDuplicateTitles() {
        Event e1 = createEvent(1, "Jazz Night", FUTURE, 100);
        Event e2 = createEvent(2, "Rock Festival", FUTURE, 200);
        Event e3 = createEvent(3, "Jazz Night", FUTURE, 150);

        EventCatalogQueries queries = new EventCatalogQueries(repositoryWith(e1, e2, e3));
        Map<String, Integer> actual = queries.maxCapacityByTitle();
        assertEquals(
                Map.of("Jazz Night", 150, "Rock Festival", 200),
                actual);
        assertThrows(
                UnsupportedOperationException.class,
                () -> actual.put("New Event", 30));
    }
}
