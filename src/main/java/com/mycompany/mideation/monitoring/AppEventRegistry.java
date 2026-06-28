package com.mycompany.mideation.monitoring;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AppEventRegistry {

    private static final int MAX_EVENTS = 50;
    private static final Instant STARTED_AT = Instant.now();
    private static final Deque<Map<String, String>> EVENTS = new ArrayDeque<>();

    static {
        record("APPLICATION", "Application metrics registry initialized");
    }

    private AppEventRegistry() {
    }

    public static Instant getStartedAt() {
        return STARTED_AT;
    }

    public static synchronized void record(String type, String message) {
        Map<String, String> event = new LinkedHashMap<>();
        event.put("timestamp", Instant.now().toString());
        event.put("type", type);
        event.put("message", message);

        EVENTS.addFirst(event);
        while (EVENTS.size() > MAX_EVENTS) {
            EVENTS.removeLast();
        }
    }

    public static synchronized List<Map<String, String>> recentEvents() {
        return Collections.unmodifiableList(new ArrayList<>(EVENTS));
    }
}
