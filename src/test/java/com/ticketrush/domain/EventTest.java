package com.ticketrush.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.HashSet;

class EventTest {
    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-01-01T00:00:00Z"),
            ZoneOffset.UTC);

    @Test
    void validEventCreated() {
        EventId id = EventId.random();
        String title = "Jazz Concert";
        Instant startsAt = Instant.parse("2026-06-01T00:00:00Z");
        int capacity = 3;
        Event event = assertDoesNotThrow(
                () -> new Event(
                        id,
                        title,
                        startsAt,
                        capacity,
                        FIXED_CLOCK));
        assertNotNull(event);
        assertEquals(id, event.getId());
        assertEquals(title, event.getTitle());
        assertEquals(startsAt, event.getStartsAt());
        assertEquals(capacity, event.getCapacity());
    }

    @Test
    void rejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new EventId(null));
    }

    @Test
    void rejectsNullEventId() {
        assertThrows(
                NullPointerException.class,
                () -> new Event(
                        null,
                        "Jazz Music Festival",
                        Instant.parse("2026-06-01T00:00:00Z"),
                        3,
                        FIXED_CLOCK));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", " ", "   ", "\t", "\n", "\r\n", " \t\n ", "\t\r\n" })
    void rejectsBlankTitle(String invalidTitle) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Event(
                        EventId.random(),
                        invalidTitle,
                        Instant.parse("2026-06-01T00:00:00Z"),
                        3,
                        FIXED_CLOCK));
    }

    @Test
    void rejectsNullStartsAt() {
        assertThrows(
                NullPointerException.class,
                () -> new Event(
                        EventId.random(),
                        "Jazz Music Festival",
                        null,
                        3,
                        FIXED_CLOCK));
    }

    @Test
    void rejectsEarlyStartsAt() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Event(
                        EventId.random(),
                        "Jazz Music Festival",
                        Instant.parse("2025-12-01T00:00:00Z"),
                        3,
                        FIXED_CLOCK));
    }

    @Test
    void rejectsStartsAtFixedClock() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Event(
                        EventId.random(),
                        "Jazz Music Festival",
                        Instant.parse("2026-01-01T00:00:00Z"),
                        3,
                        FIXED_CLOCK));
    }

    @Test
    void rejectsNegativeCapacity() {
        EventId id = EventId.random();
        assertThrows(
                IllegalArgumentException.class,
                () -> new Event(
                        id,
                        "Jazz Music Festival",
                        Instant.parse("2026-06-01T00:00:00Z"),
                        -1,
                        FIXED_CLOCK));
    }

    @Test
    void rejectsZeroCapacity() {
        EventId id = EventId.random();
        assertThrows(
                IllegalArgumentException.class,
                () -> new Event(
                        id,
                        "Jazz Music Festival",
                        Instant.parse("2026-06-01T00:00:00Z"),
                        0,
                        FIXED_CLOCK));
    }

    @Test
    void assertsEventIdsEqual() {
        UUID random_id = UUID.randomUUID();
        EventId firstId = new EventId(random_id);
        EventId secondId = new EventId(random_id);
        assertEquals(firstId, secondId);
    }

    @Test
    void assertEventsEqual() {
        UUID eventId = UUID.randomUUID();
        Event evt01 = new Event(
                new EventId(eventId),
                "Jazz Concert",
                Instant.parse("2026-06-01T00:00:00Z"),
                10,
                FIXED_CLOCK);
        Event evt02 = new Event(
                new EventId(eventId),
                "Violin Concert",
                Instant.parse("2026-07-01T00:00:00Z"),
                30,
                FIXED_CLOCK);
        assertEquals(evt01, evt02);
        HashSet<Event> events = new HashSet<>();
        events.add(evt01);
        events.add(evt02);
        assertEquals(1, events.size());
    }

    @Test
    void assertEventIdRandomNotNull() {
        EventId id = EventId.random();
        assertNotNull(id);
        assertNotNull(id.value());
    }
}
