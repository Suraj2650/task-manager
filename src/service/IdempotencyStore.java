package service;

import api.ApiResponse;
import exception.ConflictException;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores only successful responses. execute() is synchronized so checking a key,
 * performing the action, and recording its response is one atomic operation.
 */
public final class IdempotencyStore {
    private static final IdempotencyStore INSTANCE = new IdempotencyStore();
    private final Map<String, Record> records = new HashMap<>();

    private IdempotencyStore() { }

    public static IdempotencyStore getInstance() {
        return INSTANCE;
    }

    public synchronized ApiResponse execute(String key, String fingerprint, Action action) {
        if (key == null || key.trim().isEmpty()) {
            return action.run();
        }

        Record existing = records.get(key);
        if (existing != null) {
            if (!existing.fingerprint.equals(fingerprint)) {
                throw new ConflictException("Idempotency key was already used with a different request");
            }
            return existing.response;
        }

        ApiResponse response = action.run();
        if (response.getStatus() >= 200 && response.getStatus() < 300) {
            records.put(key, new Record(fingerprint, response));
        }
        return response;
    }

    /** Useful for repeatable local tests; not an API operation. */
    public synchronized void clear() {
        records.clear();
    }

    public interface Action {
        ApiResponse run();
    }

    private static final class Record {
        private final String fingerprint;
        private final ApiResponse response;

        private Record(String fingerprint, ApiResponse response) {
            this.fingerprint = fingerprint;
            this.response = response;
        }
    }
}
