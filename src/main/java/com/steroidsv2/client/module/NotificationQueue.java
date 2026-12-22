package com.steroidsv2.client.module;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Bounded, monotonic-time storage for short module-toggle notices. */
final class NotificationQueue {
    static final int CAPACITY = 6;

    static final class Notice {
        final String text;
        final long createdNanos;
        Notice(String text, long createdNanos) {
            this.text = text;
            this.createdNanos = createdNanos;
        }
    }

    private final Deque<Notice> notices = new ArrayDeque<Notice>();

    void add(String text, long nowNanos) {
        if (text == null || text.isEmpty()) return;
        while (notices.size() >= CAPACITY) notices.removeFirst();
        notices.addLast(new Notice(text, nowNanos));
    }

    List<Notice> active(long nowNanos, long lifetimeNanos) {
        while (!notices.isEmpty()
                && nowNanos - notices.peekFirst().createdNanos >= lifetimeNanos) {
            notices.removeFirst();
        }
        return new ArrayList<Notice>(notices);
    }

    void clear() { notices.clear(); }
    int size() { return notices.size(); }
}
