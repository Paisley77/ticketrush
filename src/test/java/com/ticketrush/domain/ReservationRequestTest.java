package com.ticketrush.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReservationRequestTest {
    @Test
    void acceptsValidInputs() {
        EventId eventId = EventId.random();
        CustomerId customerId = CustomerId.random();
        TicketQuantity quantity = new TicketQuantity(100);
        ReservationRequest request = assertDoesNotThrow(
                () -> new ReservationRequest(
                        eventId,
                        customerId,
                        quantity));
        assertEquals(eventId, request.eventId());
        assertEquals(customerId, request.customerId());
        assertEquals(quantity, request.quantity());
    }

    @Test
    void rejectsNullEventId() {
        assertThrows(
                NullPointerException.class,
                () -> {
                    new ReservationRequest(
                            null,
                            CustomerId.random(),
                            new TicketQuantity(100));
                });
    }

    @Test
    void rejectsNullCustomerId() {
        assertThrows(
                NullPointerException.class,
                () -> {
                    new ReservationRequest(
                            EventId.random(),
                            null,
                            new TicketQuantity(100));
                });
    }

    @Test
    void rejectsNullTicketQuantity() {
        assertThrows(
                NullPointerException.class,
                () -> {
                    new ReservationRequest(
                            EventId.random(),
                            CustomerId.random(),
                            null);
                });
    }

    @Test
    void rejectsZeroTicketQuantity() {
        TicketQuantity zeroQuantity = assertDoesNotThrow(
                () -> new TicketQuantity(0));
        assertThrows(
                IllegalArgumentException.class,
                () -> {
                    new ReservationRequest(
                            EventId.random(),
                            CustomerId.random(),
                            zeroQuantity);
                });
    }

}
