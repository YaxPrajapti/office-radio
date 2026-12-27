package com.officeradio.office_radio.entity;

import com.officeradio.office_radio.exception.HostRemovalException;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class Room {

    @Getter
    private final String id;
    private final Map<String, Participant> participants =
            new ConcurrentHashMap<>();
    @Getter
    private final String hostId;
    @Getter
    private long version = 1L;
    @Getter
    private final SongQueue songQueue = new SongQueue();

    public Room(String id, Participant creator) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Room ID is required");
        }

        Objects.requireNonNull(creator, "Creator is required");

        this.id = id;
        this.hostId = creator.id();

        participants.put(creator.id(), creator);
    }

    public synchronized boolean addParticipant(Participant participant) {
        Objects.requireNonNull(participant, "Participant is required");

        if (participants.putIfAbsent(participant.id(), participant) == null) {
            // update version because we are changing the state of room
            this.version++;
            return true;
        }
        return false;
    }

    public List<Participant> getParticipants() {
        return List.copyOf(participants.values());
    }

    public boolean hasParticipant(String participantId) {
        return participants.containsKey(participantId);
    }

    public synchronized boolean removeParticipant(String participantId) {
        Objects.requireNonNull(participantId, "Participant ID is required");

        if (hostId.equals(participantId)) {
            throw new HostRemovalException(
                    "The host cannot be removed from the room"
            );
        }

        if (participants.remove(participantId) != null) {
            this.version++;
            return true;
        }
        return false;
    }

    public synchronized RoomSnapshot snapshot() {
        return new RoomSnapshot(
                this.id,
                this.hostId,
                this.version,
                this.getParticipants(),
                this.songQueue.getItems(),
                this.songQueue.getCurrentItemId()
        );
    }

    public synchronized QueueItem addQueueItem(QueueItem queueItem) {
        songQueue.append(queueItem);
        version++;
        return queueItem;
    }
}
