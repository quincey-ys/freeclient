package dev.freeclient.event;

import dev.freeclient.FreeClient;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Thread-safe, typed event dispatch.
 *
 * <p>Listeners receive events of the exact subscribed class. A failing listener
 * is logged and isolated so remaining listeners still receive the event.</p>
 */
public final class EventBus {
    private final ConcurrentHashMap<Class<?>, CopyOnWriteArrayList<Consumer<Object>>> listeners =
            new ConcurrentHashMap<>();

    public <E> Subscription subscribe(Class<E> eventType, Consumer<? super E> listener) {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(listener, "listener");

        Consumer<Object> adapter = event -> listener.accept(eventType.cast(event));
        CopyOnWriteArrayList<Consumer<Object>> eventListeners = listeners.compute(eventType, (type, current) -> {
            CopyOnWriteArrayList<Consumer<Object>> target =
                    current == null ? new CopyOnWriteArrayList<>() : current;
            target.add(adapter);
            return target;
        });

        return () -> listeners.computeIfPresent(eventType, (type, current) -> {
            current.remove(adapter);
            return current.isEmpty() ? null : current;
        });
    }

    public <E> void post(E event) {
        Objects.requireNonNull(event, "event");
        CopyOnWriteArrayList<Consumer<Object>> eventListeners = listeners.get(event.getClass());
        if (eventListeners == null) {
            return;
        }

        for (Consumer<Object> listener : eventListeners) {
            try {
                listener.accept(event);
            } catch (RuntimeException listenerFailure) {
                FreeClient.LOGGER.error(
                        "Event listener failed for {}", event.getClass().getName(), listenerFailure
                );
            }
        }
    }

    public void clear() {
        listeners.clear();
    }
}
