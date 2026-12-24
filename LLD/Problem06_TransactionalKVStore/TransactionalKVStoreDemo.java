package lld.kvstore;

import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

// Razorpay / Stripe / Rubrik favorite: In-Memory Transactional KV Store with Nested Transactions!
class TransactionalKVStore {
    private static final Object TOMBSTONE = new Object();

    private final Map<String, String> committed = new HashMap<>();
    // Thread-local transaction stack supports nested BEGIN / COMMIT / ROLLBACK cleanly!
    private final ThreadLocal<Deque<Map<String, Object>>> txStack = ThreadLocal.withInitial(ArrayDeque::new);
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();

    public void begin() {
        txStack.get().push(new HashMap<>());
    }

    public void set(String key, String value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        Deque<Map<String, Object>> stack = txStack.get();
        if (!stack.isEmpty()) {
            stack.peek().put(key, value);
            return;
        }
        rwLock.writeLock().lock();
        try {
            committed.put(key, value);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public void delete(String key) {
        Deque<Map<String, Object>> stack = txStack.get();
        if (!stack.isEmpty()) {
            stack.peek().put(key, TOMBSTONE);
            return;
        }
        rwLock.writeLock().lock();
        try {
            committed.remove(key);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public Optional<String> get(String key) {
        // Read-your-own-writes from innermost nested transaction outward
        for (Map<String, Object> frame : txStack.get()) {
            if (frame.containsKey(key)) {
                Object val = frame.get(key);
                return val == TOMBSTONE ? Optional.empty() : Optional.of((String) val);
            }
        }
        rwLock.readLock().lock();
        try {
            return Optional.ofNullable(committed.get(key));
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public void rollback() {
        Deque<Map<String, Object>> stack = txStack.get();
        if (stack.isEmpty()) throw new IllegalStateException("No active transaction to rollback");
        stack.pop();
    }

    public void commit() {
        Deque<Map<String, Object>> stack = txStack.get();
        if (stack.isEmpty()) throw new IllegalStateException("No active transaction to commit");
        Map<String, Object> top = stack.pop();
        if (!stack.isEmpty()) {
            // Nested commit: merge changes into parent transaction frame
            stack.peek().putAll(top);
            return;
        }
        // Outermost commit: apply atomically under write lock
        rwLock.writeLock().lock();
        try {
            for (var e : top.entrySet()) {
                if (e.getValue() == TOMBSTONE) committed.remove(e.getKey());
                else committed.put(e.getKey(), (String) e.getValue());
            }
        } finally {
            rwLock.writeLock().unlock();
        }
    }
}

public class TransactionalKVStoreDemo {
    public static void main(String[] args) {
        TransactionalKVStore db = new TransactionalKVStore();
        db.set("balance", "100");

        db.begin(); // Outer TX
        db.set("balance", "200");
        db.begin(); // Nested TX
        db.delete("balance");
        if (db.get("balance").isPresent()) throw new AssertionError("Expected tombstone inside nested TX");
        db.rollback(); // Undo delete!

        if (!db.get("balance").orElse("").equals("200")) throw new AssertionError("Outer TX value lost");
        db.commit();

        if (!db.get("balance").orElse("").equals("200")) throw new AssertionError("Committed value mismatch");
        System.out.println("PASS [TransactionalKVStoreDemo]: Nested BEGIN/DELETE/ROLLBACK/COMMIT verified cleanly.");
    }
}
