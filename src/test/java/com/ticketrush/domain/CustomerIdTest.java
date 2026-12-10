package com.ticketrush.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

class CustomerIdTest {
    @Test
    void rejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    new CustomerId(null);
                });
    }

    @Test
    void assertRandom() {
        CustomerId customerId = assertDoesNotThrow(
                () -> CustomerId.random());
        assertNotNull(customerId);
    }

    @Test
    void assertCustomerIdEquals() {
        UUID id = UUID.randomUUID();
        assertEquals(
                new CustomerId(id),
                new CustomerId(id));
    }
}
