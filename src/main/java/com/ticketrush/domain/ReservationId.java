package com.ticketrush.domain;

import java.util.UUID;

public record ReservationId(UUID value) {
    public ReservationId {
        if (value == null)
            throw new IllegalArgumentException("reservation id cannot be null");
    }

    public static ReservationId random() {
        return new ReservationId(UUID.randomUUID());
    }
}
