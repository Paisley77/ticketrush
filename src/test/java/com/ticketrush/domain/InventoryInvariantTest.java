package com.ticketrush.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Random;

class InventoryInvariantTest {
    private static final String NOW = "2026-01-01T00:00:00Z";
    private static final Clock CLOCK = Clock.fixed(Instant.parse(NOW), ZoneOffset.UTC);
    private static final String FUTURE = "2026-05-01T00:00:00Z";
    private static final long SEED = 42L;
    private static final int CAPACITY = 10;

    private void assertInventoryInvariant(TicketInventory inventory) {
        assertAll(
                () -> assertTrue(inventory.getCapacity() >= 0),
                () -> assertTrue(inventory.getHeld() >= 0),
                () -> assertTrue(inventory.getAvailable() >= 0),
                () -> assertTrue(inventory.getHeld() <= inventory.getCapacity()),
                () -> assertEquals(inventory.getCapacity(), inventory.getHeld() + inventory.getAvailable()));
    }

    private Event createEvent() {
        return new Event(
                EventId.random(),
                "Ballet Festival",
                Instant.parse(FUTURE),
                CAPACITY,
                CLOCK);
    }

    private TicketInventory createInventory() {
        return new TicketInventory(
                createEvent());
    }

    @Test
    void assertFullSequence() {
        TicketInventory inventory = createInventory();
        assertInventoryInvariant(inventory);
        inventory.hold(new TicketQuantity(4));
        assertInventoryInvariant(inventory); // held = 4, available = 6
        inventory.hold(new TicketQuantity(3));
        assertInventoryInvariant(inventory); // held = 7, available = 3
        inventory.release(new TicketQuantity(2));
        assertInventoryInvariant(inventory); // held = 5, available = 5
        inventory.hold(new TicketQuantity(5));
        assertInventoryInvariant(inventory); // held = 10, available = 0
        inventory.release(new TicketQuantity(10));
        assertInventoryInvariant(inventory); // held = 0, available = 10
        assertEquals(10, inventory.getAvailable());
    }

    @Test
    void assertFullSequenceInterspersedWithInvalidOperations() {
        // Initial State: Held = 0, Available = 10
        TicketInventory inventory = createInventory();
        assertInventoryInvariant(inventory);
        // Invalid Operation: hold 11 tickets
        // Result: Held = 0, Avaialble = 10
        assertThrows(
                IllegalStateException.class,
                () -> inventory.hold(new TicketQuantity(11)));
        assertEquals(0, inventory.getHeld());
        assertEquals(10, inventory.getAvailable());
        assertInventoryInvariant(inventory);
        // Valid Operation: hold 7 tickets
        // Result: Held = 7, Available = 3
        inventory.hold(new TicketQuantity(7));
        assertInventoryInvariant(inventory);
        // Invalid Operation: release 0 ticket
        // Result: Held = 7, Available = 3
        assertThrows(
                IllegalArgumentException.class,
                () -> inventory.release(new TicketQuantity(0)));
        assertEquals(7, inventory.getHeld());
        assertEquals(3, inventory.getAvailable());
        assertInventoryInvariant(inventory);
        // Valid Operation: release 2 tickets
        // Result: Held = 5, Available = 5
        inventory.release(new TicketQuantity(2));
        assertEquals(5, inventory.getHeld());
        assertEquals(5, inventory.getAvailable());
        assertInventoryInvariant(inventory);
    }

    @Test
    void randomizedOperationsPreserveInvariants() {
        TicketInventory inventory = createInventory();
        Random random = new Random(SEED);
        int expectedAvailable = CAPACITY;
        for (int step = 0; step < 500; ++step) {
            boolean isHold = random.nextBoolean();
            // In some fixed interval test extreme value.
            // In other cases, generate a random integer; amount might be 0, or larger than
            // CAPACITY
            int amount = (step % 37 == 0) ? Integer.MAX_VALUE : random.nextInt(CAPACITY + 6);
            TicketQuantity quantity = new TicketQuantity(amount);
            int expectedHeld = CAPACITY - expectedAvailable; // Initially, expectedHeld = 0
            String context = "Step " + step + ": " + (isHold ? "Hold" : "Release") + " " + amount;
            if (isHold) {
                // Assert exception when holding 0 tickets
                if (amount == 0) {
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> inventory.hold(quantity),
                            context);
                } else if (amount > expectedAvailable) {
                    assertThrows(
                            IllegalStateException.class,
                            () -> inventory.hold(quantity),
                            context);
                } else {
                    inventory.hold(quantity);
                    expectedAvailable -= amount;
                }
            } else { // Release
                if (amount == 0) {
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> inventory.release(quantity),
                            context);
                } else if (amount > expectedHeld) {
                    assertThrows(
                            IllegalStateException.class,
                            () -> inventory.release(quantity),
                            context);
                } else {
                    inventory.release(quantity);
                    expectedAvailable += amount;
                }
            }

            // Validate inventory invariants against reference model
            final int expected = expectedAvailable;
            assertAll(
                    context,
                    () -> assertEquals(expected, inventory.getAvailable()),
                    () -> assertEquals(CAPACITY - expected, inventory.getHeld()),
                    () -> assertTrue(inventory.getAvailable() >= 0),
                    () -> assertTrue(inventory.getHeld() >= 0),
                    () -> assertEquals(CAPACITY, inventory.getAvailable() + inventory.getHeld()));
        }
    }
}
