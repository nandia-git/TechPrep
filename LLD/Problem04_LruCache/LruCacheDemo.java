package lld.lrucache;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

class ThreadSafeLruCache<K, V> {
    private static class Node<K, V> {
        final K key;
        V value;
        long expiresAtMs;
        Node<K, V> prev, next;
        Node(K key, V value, long expiresAtMs) {
            this.key = key;
            this.value = value;
            this.expiresAtMs = expiresAtMs;
        }
    }

    private final int capacity;
    private final Clock clock;
    private final Map<K, Node<K, V>> map = new HashMap<>();
    private final Node<K, V> head = new Node<>(null, null, Long.MAX_VALUE);
    private final Node<K, V> tail = new Node<>(null, null, Long.MAX_VALUE);
    // NOTE: Must be an EXCLUSIVE lock (NOT ReadWriteLock!) because get() mutates DLL recency order!
    private final ReentrantLock lock = new ReentrantLock();

    ThreadSafeLruCache(int capacity, Clock clock) {
        if (capacity < 0) throw new IllegalArgumentException("capacity >= 0");
        this.capacity = capacity;
        this.clock = clock;
        head.next = tail;
        tail.prev = head;
    }

    public Optional<V> get(K key) {
        lock.lock();
        try {
            Node<K, V> node = map.get(key);
            if (node == null) return Optional.empty();
            if (clock.millis() >= node.expiresAtMs) {
                removeNode(node);
                map.remove(key);
                return Optional.empty();
            }
            moveToFront(node);
            return Optional.of(node.value);
        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value, long ttlMs) {
        if (capacity == 0) return;
        lock.lock();
        try {
            long exp = ttlMs <= 0 ? Long.MAX_VALUE : clock.millis() + ttlMs;
            Node<K, V> existing = map.get(key);
            if (existing != null) {
                existing.value = value;
                existing.expiresAtMs = exp;
                moveToFront(existing);
                return;
            }
            if (map.size() == capacity) {
                Node<K, V> lru = tail.prev;
                removeNode(lru);
                map.remove(lru.key);
            }
            Node<K, V> fresh = new Node<>(key, value, exp);
            addToFront(fresh);
            map.put(key, fresh);
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try { return map.size(); } finally { lock.unlock(); }
    }

    private void moveToFront(Node<K, V> n) { removeNode(n); addToFront(n); }
    private void addToFront(Node<K, V> n) {
        n.next = head.next; n.prev = head;
        head.next.prev = n; head.next = n;
    }
    private void removeNode(Node<K, V> n) {
        n.prev.next = n.next; n.next.prev = n.prev;
    }
}

public class LruCacheDemo {
    public static void main(String[] args) throws InterruptedException {
        ThreadSafeLruCache<Integer, String> cache = new ThreadSafeLruCache<>(2, Clock.systemUTC());
        cache.put(1, "A", 60_000);
        cache.put(2, "B", 60_000);
        cache.get(1); // 1 is now MRU, 2 is LRU
        cache.put(3, "C", 60_000); // evicts 2
        if (cache.get(2).isPresent() || cache.get(1).isEmpty()) {
            throw new AssertionError("LRU eviction order failed!");
        }

        // Concurrency stress test: 32 threads hammered get/put simultaneously
        ThreadSafeLruCache<Integer, Integer> stress = new ThreadSafeLruCache<>(50, Clock.systemUTC());
        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch done = new CountDownLatch(32);
        for (int t = 0; t < 32; t++) {
            final int tid = t;
            pool.submit(() -> {
                try {
                    for (int i = 0; i < 500; i++) {
                        int k = (tid * 31 + i) % 100;
                        stress.put(k, i, 60_000);
                        stress.get(k);
                    }
                } finally { done.countDown(); }
            });
        }
        done.await();
        pool.shutdown();
        if (stress.size() > 50) throw new AssertionError("Capacity invariant violated!");
        System.out.println("PASS [LruCacheDemo]: O(1) LRU + TTL + 32-thread concurrent stress test (size=" + stress.size() + ").");
    }
}
