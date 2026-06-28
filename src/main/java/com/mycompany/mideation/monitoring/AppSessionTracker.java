package com.mycompany.mideation.monitoring;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.concurrent.atomic.AtomicInteger;

@WebListener
public class AppSessionTracker implements HttpSessionListener {

    private static final AtomicInteger ACTIVE_SESSIONS = new AtomicInteger(0);

    public static int getActiveSessions() {
        return ACTIVE_SESSIONS.get();
    }

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        int total = ACTIVE_SESSIONS.incrementAndGet();
        AppEventRegistry.record("SESSION", "HTTP session created. Active sessions: " + total);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        int total = Math.max(0, ACTIVE_SESSIONS.decrementAndGet());
        AppEventRegistry.record("SESSION", "HTTP session destroyed. Active sessions: " + total);
    }
}
