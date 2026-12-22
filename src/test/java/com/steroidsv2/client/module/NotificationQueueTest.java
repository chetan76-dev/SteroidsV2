package com.steroidsv2.client.module;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class NotificationQueueTest {
    @Test
    public void queueIsBoundedAndKeepsNewestNotices() {
        NotificationQueue queue = new NotificationQueue();
        for (int i = 0; i < NotificationQueue.CAPACITY + 3; i++) {
            queue.add("notice " + i, i);
        }

        assertEquals(NotificationQueue.CAPACITY, queue.size());
        List<NotificationQueue.Notice> active = queue.active(20, 100);
        assertEquals("notice 3", active.get(0).text);
        assertEquals("notice 8", active.get(active.size() - 1).text);
    }

    @Test
    public void expirationUsesMonotonicElapsedTimeAndDisableCanClearQueue() {
        NotificationQueue queue = new NotificationQueue();
        queue.add("old", 100L);
        queue.add("new", 150L);

        List<NotificationQueue.Notice> active = queue.active(200L, 75L);
        assertEquals(1, active.size());
        assertEquals("new", active.get(0).text);

        queue.clear();
        assertEquals(0, queue.active(200L, 75L).size());
    }
}
