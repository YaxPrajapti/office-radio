package com.officeradio.office_radio.entity;

import java.time.Instant;

public record QueueItem(
        String id,
        String youtubeUrl,
        String addedByParticipantId,
        String addedByDisplayName,
        Instant addedAt
) {
    public QueueItem {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Queue item ID is required");
        }
        if (youtubeUrl == null || youtubeUrl.isBlank()) {
            throw new IllegalArgumentException("YouTube URL is required");
        }
        if (addedByParticipantId == null || addedByParticipantId.isBlank()) {
            throw new IllegalArgumentException("Adding participant ID is required");
        }
        if (addedByDisplayName == null || addedByDisplayName.isBlank()) {
            throw new IllegalArgumentException("Adding participant name is required");
        }
        if (addedAt == null) {
            throw new IllegalArgumentException("Added timestamp is required");
        }
    }
}
