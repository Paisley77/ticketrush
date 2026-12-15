package com.ticketrush.repository;

import com.ticketrush.domain.Event;
import com.ticketrush.domain.EventId;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.Clock;
import java.time.ZoneOffset;

import java.util.UUID;
import java.util.Optional;
import java.util.List;
import java.util.HashSet;

class InMemoryEventRepositoryTest {
    private static final String NOW = "2026-01-01T00:00:00Z";
    private static final Clock CLOCK = Clock.fixed(Instant.parse(NOW), ZoneOffset.UTC);
    private static final String FUTURE = "2026-05-01T00:00:00Z";

    private Event createEvent(EventId id, String title, int capacity) {
        return new Event(
                id,
                title,
                Instant.parse(FUTURE),
                capacity,
                CLOCK);
    }

    @Test
    void savesAndFindsEvent() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        Event event = createEvent(EventId.random(), "Happy Lemon", 100);
        repository.save(event);
        Event found = repository.findById(event.getId()).orElseThrow();
        assertEquals(event.getId(), found.getId());
        assertEquals("Happy Lemon", found.getTitle());
        assertEquals(1, repository.size());
    }

    @Test
    void newRepositoryStartsEmpty() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        assertEquals(0, repository.size());
    }

    @Test
    void unknownIDProcessedCorrectly() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        assertEquals(Optional.empty(), repository.findById(EventId.random()));
    }

    @Test
    void acceptsNewEventIdSameUUID() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        Event event = createEvent(EventId.random(), "Happy Lemon", 100);
        repository.save(event);
        EventId newEventId = new EventId(event.getId().value());
        Event found = repository.findById(newEventId).orElseThrow();
        assertEquals(event.getId(), found.getId());
        assertEquals("Happy Lemon", found.getTitle());
        assertEquals(100, found.getCapacity());
        assertEquals(1, repository.size());
    }

    @Test
    void rejectsDuplicateIDs() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        Event event = createEvent(EventId.random(), "Happy Lemon", 100);
        repository.save(event);
        EventId duplicateEventId = new EventId(event.getId().value());
        Event newEvent = createEvent(
                duplicateEventId,
                "Sad Lemon",
                20);
        assertThrows(
                IllegalStateException.class,
                () -> repository.save(newEvent));
        assertEquals(1, repository.size());
        Event oldEvent = repository.findById(event.getId()).orElseThrow();
        assertEquals(event.getId(), oldEvent.getId());
        assertEquals("Happy Lemon", oldEvent.getTitle());
        assertEquals(100, oldEvent.getCapacity());
    }

    @Test
    void acceptsDifferentIDsSameTitle() {
        // Create and save old event
        InMemoryEventRepository repository = new InMemoryEventRepository();
        Event oldEvent = createEvent(EventId.random(), "Happy Lemon", 100);
        assertDoesNotThrow(() -> repository.save(oldEvent));
        assertEquals(1, repository.size());

        // Create a new event with a different EventId object but same title and same
        // capacity
        // Assert the new event is successfully saved to the repository
        UUID oldUUID = oldEvent.getId().value();
        UUID newUUID = new UUID(oldUUID.getMostSignificantBits(), oldUUID.getLeastSignificantBits() ^ 1L);
        assertNotEquals(oldUUID, newUUID);
        Event newEvent = createEvent(new EventId(newUUID), "Happy Lemon", 100);
        assertDoesNotThrow(() -> repository.save(newEvent));
        assertEquals(2, repository.size());
    }

    @Test
    void rejectsNullEvent() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        assertThrows(NullPointerException.class, () -> repository.save(null));
    }

    @Test
    void rejectsNullLookupID() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        Event event = createEvent(EventId.random(), "Happy Lemon", 100);
        repository.save(event);
        assertThrows(NullPointerException.class, () -> repository.findById(null));
    }

    @Test
    void assertFindAll() {
        InMemoryEventRepository repository = new InMemoryEventRepository();
        Event event01 = createEvent(EventId.random(), "Happy Lemon", 100);
        repository.save(event01);
        // Create a different UUID to ensure two events are saved
        UUID firstUUID = event01.getId().value();
        UUID secondUUID = new UUID(firstUUID.getMostSignificantBits(), firstUUID.getLeastSignificantBits() ^ 1L);
        assertNotEquals(firstUUID, secondUUID);
        Event event02 = createEvent(new EventId(secondUUID), "Orange Burst", 500);
        repository.save(event02);
        List<Event> events = repository.findAll();
        List<Event> expected = List.of(event01, event02);
        assertEquals(2, events.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(events));

        // Ensure that the returned event list is unmodifiable
        UUID thirdUUID = UUID.randomUUID();
        while (thirdUUID.equals(firstUUID) || thirdUUID.equals(secondUUID))
            thirdUUID = UUID.randomUUID();
        Event event03 = createEvent(new EventId(thirdUUID), "Ballon Sky", 50);
        assertThrows(
                UnsupportedOperationException.class,
                () -> events.add(event03));

        // Ensure that after saving another event the prevous findAll() snapshot does
        // not change
        repository.save(event03);
        assertEquals(3, repository.size());
        assertEquals(3, repository.findAll().size());
        assertEquals(2, events.size());
        assertEquals(new HashSet<>(expected), new HashSet<>(events));
    }
}
