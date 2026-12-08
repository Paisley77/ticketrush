package com.ticketrush.domain;

import java.util.UUID;

public record EventId(UUID value) {
    public EventId {
        if (value == null)
            throw new IllegalArgumentException("value cannot be null");
    }

    public static EventId random() {
        return new EventId(UUID.randomUUID());
    }
}
