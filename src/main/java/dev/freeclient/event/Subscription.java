package dev.freeclient.event;

/**
 * Handle for removing an event listener.
 */
@FunctionalInterface
public interface Subscription extends AutoCloseable {
    void unsubscribe();

    @Override
    default void close() {
        unsubscribe();
    }
}
