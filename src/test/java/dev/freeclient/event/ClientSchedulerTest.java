package dev.freeclient.event;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientSchedulerTest {
    @Test
    void executesTasksInFifoOrder() {
        ClientScheduler scheduler = new ClientScheduler();
        List<Integer> order = new ArrayList<>();

        scheduler.schedule(() -> order.add(1));
        scheduler.schedule(() -> order.add(2));
        scheduler.schedule(() -> order.add(3));

        assertEquals(3, scheduler.tick());
        assertEquals(List.of(1, 2, 3), order);
    }

    @Test
    void isolatesTaskFailures() {
        ClientScheduler scheduler = new ClientScheduler();
        AtomicInteger completed = new AtomicInteger();

        scheduler.schedule(() -> {
            throw new IllegalStateException("expected test failure");
        });
        scheduler.schedule(completed::incrementAndGet);

        assertEquals(2, scheduler.tick());
        assertEquals(1, completed.get());
    }

    @Test
    void limitsWorkPerTickAndRetainsRemainingTasks() {
        ClientScheduler scheduler = new ClientScheduler();
        AtomicInteger completed = new AtomicInteger();

        for (int i = 0; i < 300; i++) {
            scheduler.schedule(completed::incrementAndGet);
        }

        assertEquals(256, scheduler.tick());
        assertEquals(256, completed.get());
        assertEquals(44, scheduler.tick());
        assertEquals(300, completed.get());
    }
}
