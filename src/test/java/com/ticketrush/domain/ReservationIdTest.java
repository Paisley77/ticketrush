package com.ticketrush.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

class ReservationIdTest {
    @Test
    void rejectsNullId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    new ReservationId(null);
                });
    }

    @Test
    void assertRandom() {
        ReservationId reservationId = assertDoesNotThrow(
                () -> ReservationId.random());
        assertNotNull(reservationId);
    }

    @Test
    void assertReservationIdEquals() {
        UUID id = UUID.randomUUID();
        assertEquals(
                new ReservationId(id),
                new ReservationId(id));
    }
}
