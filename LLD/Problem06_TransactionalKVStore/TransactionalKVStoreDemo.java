package lld.kvstore;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantReadWriteLock;

// Razorpay / Stripe / Rubrik favorite: In-Memory Transactional KV Store with Nested Transactions + OCC!
class TransactionalKVStore {
    private static final Object TOMBSTONE = new Object();

    private static class TxFrame {
        final Map<String, Object> writes = new HashMap<>();
        final Map<String, Long> readVersions = new HashMap<>();
    }

    private final Map<String, String> committed = new HashMap<>();
    private final Map<String, Long> versions = new HashMap<>();
    // Thread-local transaction stack; cleaned up via txStack.remove() when empty to prevent thread-pool leaks!
    private final ThreadLocal<Deque<TxFrame>> txStack = new ThreadLocal<>();
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();

    private Deque<TxFrame> stackOrNull() {
        return txStack.get();
    }

    public void begin() {
        Deque<TxFrame> stack = txStack.get();
        if (stack == null) {
            stack = new ArrayDeque<>();
            txStack.set(stack);
        }
        stack.push(new TxFrame());
    }

    public void set(String key, String value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        Deque<TxFrame> stack = stackOrNull();
        if (stack != null && !stack.isEmpty()) {
            stack.peek().writes.put(key, value);
            return;
        }
        rwLock.writeLock().lock();
        try {
            committed.put(key, value);
            versions.merge(key, 1L, Long::sum);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public void delete(String key) {
        Deque<TxFrame> stack = stackOrNull();
        if (stack != null && !stack.isEmpty()) {
            stack.peek().writes.put(key, TOMBSTONE);
            return;
        }
        rwLock.writeLock().lock();
        try {
            committed.remove(key);
            versions.merge(key, 1L, Long::sum);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public Optional<String> get(String key) {
        Deque<TxFrame> stack = stackOrNull();
        if (stack != null && !stack.isEmpty()) {
            for (TxFrame frame : stack) {
                if (frame.writes.containsKey(key)) {
                    Object val = frame.writes.get(key);
                    return val == TOMBSTONE ? Optional.empty() : Optional.of((String) val);
                }
            }
        }
        rwLock.readLock().lock();
        try {
            if (stack != null && !stack.isEmpty()) {
                stack.peek().readVersions.putIfAbsent(key, versions.getOrDefault(key, 0L));
            }
            return Optional.ofNullable(committed.get(key));
        } finally {
            rwLock.readLock().unlock();
        }
    }

    public void rollback() {
        Deque<TxFrame> stack = stackOrNull();
        if (stack == null || stack.isEmpty()) throw new IllegalStateException("No active transaction to rollback");
        stack.pop();
        if (stack.isEmpty()) txStack.remove();
    }

    public void commit() {
        Deque<TxFrame> stack = stackOrNull();
        if (stack == null || stack.isEmpty()) throw new IllegalStateException("No active transaction to commit");
        TxFrame top = stack.pop();
        if (!stack.isEmpty()) {
            // Nested commit: merge writes and read-set versions into parent frame
            TxFrame parent = stack.peek();
            parent.writes.putAll(top.writes);
            for (var e : top.readVersions.entrySet()) {
                parent.readVersions.putIfAbsent(e.getKey(), e.getValue());
            }
            return;
        }
        txStack.remove(); // Clean up ThreadLocal to prevent memory leaks in worker pools!
        // Outermost commit: verify Optimistic Concurrency Control (OCC) read-set before applying atomically
        rwLock.writeLock().lock();
        try {
            for (var e : top.readVersions.entrySet()) {
                long currentVer = versions.getOrDefault(e.getKey(), 0L);
                if (currentVer != e.getValue()) {
                    throw new ConcurrentModificationException(
                        "OCC conflict on key '" + e.getKey() + "': expected v" + e.getValue() + ", found v" + currentVer
                    );
                }
            }
            for (var e : top.writes.entrySet()) {
                if (e.getValue() == TOMBSTONE) committed.remove(e.getKey());
                else committed.put(e.getKey(), (String) e.getValue());
                versions.merge(e.getKey(), 1L, Long::sum);
            }
        } finally {
            rwLock.writeLock().unlock();
        }
    }
}

public class TransactionalKVStoreDemo {
    public static void main(String[] args) throws InterruptedException {
        TransactionalKVStore db = new TransactionalKVStore();
        db.set("balance", "100");

        // 1. Nested BEGIN / DELETE / ROLLBACK / COMMIT
        db.begin();
        db.set("balance", "200");
        db.begin();
        db.delete("balance");
        if (db.get("balance").isPresent()) throw new AssertionError("Expected tombstone inside nested TX");
        db.rollback();
        if (!db.get("balance").orElse("").equals("200")) throw new AssertionError("Outer TX value lost");
        db.commit();
        if (!db.get("balance").orElse("").equals("200")) throw new AssertionError("Committed value mismatch");

        // 2. Concurrent OCC lost-update detection: 2 threads read balance=200 simultaneously; only 1 commits!
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch bothRead = new CountDownLatch(2);
        AtomicInteger commits = new AtomicInteger(0);
        AtomicInteger conflicts = new AtomicInteger(0);
        for (int i = 0; i < 2; i++) {
            final int add = (i == 0) ? 50 : 75;
            pool.submit(() -> {
                db.begin();
                int cur = Integer.parseInt(db.get("balance").orElseThrow());
                bothRead.countDown();
                try {
                    bothRead.await();
                    db.set("balance", String.valueOf(cur + add));
                    db.commit();
                    commits.incrementAndGet();
                } catch (ConcurrentModificationException cme) {
                    conflicts.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        if (commits.get() != 1 || conflicts.get() != 1) {
            throw new AssertionError("Expected 1 commit + 1 OCC conflict, got commits=" + commits.get() + " conflicts=" + conflicts.get());
        }
        System.out.println("PASS [TransactionalKVStoreDemo]: Nested BEGIN/ROLLBACK/COMMIT + concurrent OCC conflict detection verified.");
    }
}
