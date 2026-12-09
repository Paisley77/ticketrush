package com.ticketrush.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.Clock;
import java.time.ZoneOffset;

class TicketInventoryTest {
    private final String fixedFuture = "2026-06-01T00:00:00Z";
    private static final String fixedNow = "2026-01-01T00:00:00Z";
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse(fixedNow), ZoneOffset.UTC);

    @Test
    void ticketQuantityRejectsNegative() {
        assertThrows(IllegalArgumentException.class, () -> new TicketQuantity(-1));
    }

    @Test
    void ticketQuantityAllowsZero() {
        assertDoesNotThrow(() -> new TicketQuantity(0));
    }

    @Test
    void ticketQuantityComparesEqual() {
        assertEquals(
                new TicketQuantity(100),
                new TicketQuantity(100));
    }

    @Test
    void inventoryStartsWithFullAvailability() {
        Event event = new Event(EventId.random(), "Jazz Night", Instant.parse(fixedFuture), 100, FIXED_CLOCK);
        TicketInventory inventory = new TicketInventory(event);
        assertEquals(100, inventory.getCapacity());
        assertEquals(0, inventory.getHeld());
        assertEquals(100, inventory.getAvailable());
    }

    @Test
    void inventoryHold3From10() {
        Event event = new Event(EventId.random(), "Jazz Night", Instant.parse(fixedFuture), 10, FIXED_CLOCK);
        TicketInventory inventory = new TicketInventory(event);
        inventory.hold(new TicketQuantity(3));
        assertEquals(7, inventory.getAvailable());
    }

    @Test
    void inventoryHoldLastAvailable() {
        Event event = new Event(EventId.random(), "Jazz Night", Instant.parse(fixedFuture), 1, FIXED_CLOCK);
        TicketInventory inventory = new TicketInventory(event);
        assertDoesNotThrow(
                () -> {
                    inventory.hold(new TicketQuantity(1));
                });
        assertEquals(1, inventory.getHeld());
        assertEquals(0, inventory.getAvailable());
    }

    @Test
    void inventoryHoldMoreThanAvailableFails() {
        Event event = new Event(EventId.random(), "Jazz Night", Instant.parse(fixedFuture), 100, FIXED_CLOCK);
        TicketInventory inventory = new TicketInventory(event);
        assertThrows(
                IllegalStateException.class,
                () -> {
                    inventory.hold(new TicketQuantity(101));
                });
    }

    @Test
    void inventoryHoldZeroFails() {
        Event event = new Event(EventId.random(), "Jazz Night", Instant.parse(fixedFuture), 100, FIXED_CLOCK);
        TicketInventory inventory = new TicketInventory(event);
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    inventory.hold(new TicketQuantity(0));
                });
    }

    @Test
    void inventoryHoldNullFails() {
        Event event = new Event(EventId.random(), "Jazz Night", Instant.parse(fixedFuture), 100, FIXED_CLOCK);
        TicketInventory inventory = new TicketInventory(event);
        assertThrows(
                NullPointerException.class,
                () -> {
                    inventory.hold(null);
                });
    }

    @Test
    void inventoryReleaseIncreasesAvailability() {
        Event event = new Event(EventId.random(), "Jazz Night", Instant.parse(fixedFuture), 100, FIXED_CLOCK);
        TicketInventory inventory = new TicketInventory(event);
        inventory.hold(new TicketQuantity(20));
        int availableBefore = inventory.getAvailable(); // 80
        inventory.release(new TicketQuantity(5));
        int availableAfter = inventory.getAvailable(); // 85
        assertEquals(80, availableBefore);
        assertEquals(85, availableAfter);
        assertEquals(15, inventory.getHeld());
    }

    @Test
    void inventoryReleaseMoreThanHeldFails() {
        Event event = new Event(EventId.random(), "Jazz Night", Instant.parse(fixedFuture), 100, FIXED_CLOCK);
        TicketInventory inventory = new TicketInventory(event);
        inventory.hold(new TicketQuantity(20));
        assertThrows(
                IllegalStateException.class,
                () -> {
                    inventory.release(new TicketQuantity(25));
                });
        assertEquals(20, inventory.getHeld());
        assertEquals(80, inventory.getAvailable());
    }

    @Test
    void inventoryReleaseZeroFails() {
        Event event = new Event(EventId.random(), "Jazz Night", Instant.parse(fixedFuture), 100, FIXED_CLOCK);
        TicketInventory inventory = new TicketInventory(event);
        inventory.hold(new TicketQuantity(20));
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    inventory.release(new TicketQuantity(0));
                });
    }

    @Test
    void inventoryNeverBecomesNegative() {
        Event event = new Event(
                EventId.random(),
                "Jazz Night",
                Instant.parse(fixedFuture),
                10,
                FIXED_CLOCK);

        TicketInventory inventory = new TicketInventory(event);

        // Reserve all tickets.
        inventory.hold(new TicketQuantity(10));

        assertEquals(0, inventory.getAvailable());

        // Attempt to reserve one additional ticket.
        assertThrows(
                IllegalStateException.class,
                () -> inventory.hold(new TicketQuantity(1)));

        // Inventory must remain unchanged.
        assertEquals(10, inventory.getHeld());
        assertEquals(0, inventory.getAvailable());
    }

    @Test
    void inventoryRejectsIntegerOverflow() {
        Event event = new Event(
                EventId.random(),
                "Jazz Night",
                Instant.parse(fixedFuture),
                10,
                FIXED_CLOCK);

        TicketInventory inventory = new TicketInventory(event);

        inventory.hold(new TicketQuantity(1));

        assertThrows(
                IllegalStateException.class,
                () -> inventory.hold(
                        new TicketQuantity(Integer.MAX_VALUE)));

        assertEquals(1, inventory.getHeld());
        assertEquals(9, inventory.getAvailable());
    }
}
