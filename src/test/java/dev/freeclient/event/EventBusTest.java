package dev.freeclient.event;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventBusTest {
    @Test
    void dispatchesToSubscribersOfExactEventType() {
        EventBus bus = new EventBus();
        AtomicInteger received = new AtomicInteger();

        bus.subscribe(String.class, event -> received.incrementAndGet());
        bus.post("tick");

        assertEquals(1, received.get());
    }

    @Test
    void subscriptionCanBeClosed() {
        EventBus bus = new EventBus();
        AtomicInteger received = new AtomicInteger();

        Subscription subscription = bus.subscribe(String.class, event -> received.incrementAndGet());
        subscription.close();
        bus.post("tick");

        assertEquals(0, received.get());
    }

    @Test
    void failingListenerDoesNotBlockOtherListeners() {
        EventBus bus = new EventBus();
        AtomicInteger received = new AtomicInteger();

        bus.subscribe(String.class, event -> {
            throw new IllegalStateException("expected test failure");
        });
        bus.subscribe(String.class, event -> received.incrementAndGet());

        bus.post("tick");

        assertEquals(1, received.get());
    }
}
