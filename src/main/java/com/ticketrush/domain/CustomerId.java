package com.ticketrush.domain;

import java.util.UUID;

public record CustomerId(UUID value) {
    public CustomerId {
        if (value == null)
            throw new IllegalArgumentException("Customer ID cannot be null");
    }

    public static CustomerId random() {
        return new CustomerId(UUID.randomUUID());
    }
}
