package dev.freeclient.event;

import dev.freeclient.FreeClient;

import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Queues work for execution during the client tick.
 *
 * <p>Tasks may be submitted from any thread. They execute in FIFO order on the
 * client thread when {@link #tick()} drains the queue. A per-tick limit prevents
 * a continuously replenished queue from monopolizing a tick.</p>
 */
public final class ClientScheduler {
    private static final int MAX_TASKS_PER_TICK = 256;

    private final ConcurrentLinkedQueue<Runnable> tasks = new ConcurrentLinkedQueue<>();

    public void schedule(Runnable task) {
        tasks.add(Objects.requireNonNull(task, "task"));
    }

    /**
     * Executes up to the per-tick limit of queued tasks.
     *
     * @return number of tasks attempted
     */
    public int tick() {
        int processed = 0;
        Runnable task;

        while (processed < MAX_TASKS_PER_TICK && (task = tasks.poll()) != null) {
            processed++;
            try {
                task.run();
            } catch (RuntimeException taskFailure) {
                FreeClient.LOGGER.error("Scheduled client task failed", taskFailure);
            }
        }

        return processed;
    }
}
