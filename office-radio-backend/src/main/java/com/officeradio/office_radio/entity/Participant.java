package com.officeradio.office_radio.entity;

import java.time.Instant;

public record Participant(
        String id,
        String displayName,
        Instant joinedAt,
        boolean connected
) {
    public Participant {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Participant ID is required");
        }

        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Display name is required");
        }
    }

    public Participant(String id, String displayName) {
        this(id, displayName, Instant.now(), true);
    }
}