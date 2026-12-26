package com.officeradio.office_radio.entity;

import java.util.ArrayList;
import java.util.List;

public class SongQueue {

    private final List<QueueItem> items = new ArrayList<>();
    private String currentItemId;

    public synchronized void append(QueueItem item) {
        items.add(item);
    }

    public synchronized List<QueueItem> getItems() {
        return List.copyOf(items);
    }

    public synchronized String getCurrentItemId() {
        return currentItemId;
    }

    public synchronized void setCurrentItemId(String currentItemId) {
        this.currentItemId = currentItemId;
    }
}
