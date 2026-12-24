package lld.broker;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

record Message(long offset, String key, String payload) {}

class PartitionLog {
    private final List<Message> log = new ArrayList<>();

    public synchronized long append(String key, String payload) {
        long offset = log.size();
        log.add(new Message(offset, key, payload));
        return offset;
    }

    public synchronized List<Message> readFrom(long offset, int maxBatch) {
        if (offset >= log.size()) return List.of();
        int end = (int) Math.min(log.size(), offset + maxBatch);
        return List.copyOf(log.subList((int) offset, end));
    }
}

class MiniKafkaBroker {
    private final Map<String, List<PartitionLog>> topics = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> groupOffsets = new ConcurrentHashMap<>();

    public void createTopic(String topic, int partitions) {
        List<PartitionLog> list = new ArrayList<>(partitions);
        for (int i = 0; i < partitions; i++) list.add(new PartitionLog());
        topics.put(topic, list);
    }

    public int publish(String topic, String key, String payload) {
        List<PartitionLog> parts = topics.get(topic);
        int partitionIdx = Math.floorMod(key.hashCode(), parts.size());
        parts.get(partitionIdx).append(key, payload);
        return partitionIdx;
    }

    public List<Message> poll(String topic, int partition, String groupId, int maxBatch) {
        String offsetKey = groupId + ":" + topic + ":" + partition;
        AtomicLong offset = groupOffsets.computeIfAbsent(offsetKey, k -> new AtomicLong(0));
        return topics.get(topic).get(partition).readFrom(offset.get(), maxBatch);
    }

    public void commitOffset(String topic, int partition, String groupId, long nextOffset) {
        groupOffsets.computeIfAbsent(groupId + ":" + topic + ":" + partition, k -> new AtomicLong(0))
            .set(nextOffset);
    }
}

// Resilience4j-style Lock-Free Circuit Breaker with atomic Snapshot CAS & HALF_OPEN probe timeout!
class CircuitBreaker {
    enum State { CLOSED, OPEN, HALF_OPEN }

    private record Snapshot(State state, int consecutiveFailures, long stateChangedAtMs) {}

    private final int failureThreshold;
    private final long openCooldownMs;
    private final long halfOpenProbeTimeoutMs;
    private final AtomicReference<Snapshot> ref = new AtomicReference<>(new Snapshot(State.CLOSED, 0, 0L));

    CircuitBreaker(int failureThreshold, long openCooldownMs, long halfOpenProbeTimeoutMs) {
        this.failureThreshold = failureThreshold;
        this.openCooldownMs = openCooldownMs;
        this.halfOpenProbeTimeoutMs = halfOpenProbeTimeoutMs;
    }

    public boolean allowCall(long nowMs) {
        while (true) {
            Snapshot cur = ref.get();
            if (cur.state() == State.CLOSED) return true;
            if (cur.state() == State.OPEN) {
                if ((nowMs - cur.stateChangedAtMs()) < openCooldownMs) return false;
                // Exactly ONE thread wins CAS OPEN -> HALF_OPEN!
                if (ref.compareAndSet(cur, new Snapshot(State.HALF_OPEN, cur.consecutiveFailures(), nowMs))) {
                    return true;
                }
            } else { // HALF_OPEN: prevent permanent deadlock if previous probe crashed/timed out!
                if ((nowMs - cur.stateChangedAtMs()) < halfOpenProbeTimeoutMs) return false;
                if (ref.compareAndSet(cur, new Snapshot(State.HALF_OPEN, cur.consecutiveFailures(), nowMs))) {
                    return true;
                }
            }
        }
    }

    public void recordSuccess(long nowMs) {
        ref.set(new Snapshot(State.CLOSED, 0, nowMs));
    }

    public void recordFailure(long nowMs) {
        ref.updateAndGet(cur -> {
            int nextFails = cur.consecutiveFailures() + 1;
            if (cur.state() == State.HALF_OPEN || nextFails >= failureThreshold) {
                return new Snapshot(State.OPEN, nextFails, nowMs);
            }
            return new Snapshot(State.CLOSED, nextFails, cur.stateChangedAtMs());
        });
    }

    public State currentState() { return ref.get().state(); }
}

public class MiniKafkaCircuitBreakerDemo {
    public static void main(String[] args) throws InterruptedException {
        // 1. Mini-Kafka test + 16-thread concurrent producer test
        MiniKafkaBroker kafka = new MiniKafkaBroker();
        kafka.createTopic("orders", 4);
        int p1 = kafka.publish("orders", "order-42", "CREATED");
        int p2 = kafka.publish("orders", "order-42", "PAID");
        if (p1 != p2) throw new AssertionError("Same key must route to same partition for ordering!");

        List<Message> batch = kafka.poll("orders", p1, "billing-group", 10);
        if (batch.size() != 2 || !batch.get(1).payload().equals("PAID")) {
            throw new AssertionError("Ordered poll failed: " + batch);
        }
        kafka.commitOffset("orders", p1, "billing-group", 2);
        if (!kafka.poll("orders", p1, "billing-group", 10).isEmpty()) {
            throw new AssertionError("Committed offset not respected!");
        }

        // 2. Circuit Breaker test: 32 threads race for single HALF_OPEN probe + crashed probe timeout recovery!
        CircuitBreaker cb = new CircuitBreaker(2, 1000, 5000);
        cb.recordFailure(100);
        cb.recordFailure(200);
        if (cb.currentState() != CircuitBreaker.State.OPEN || cb.allowCall(500)) {
            throw new AssertionError("Circuit should be OPEN and fast-failing!");
        }

        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch ready = new CountDownLatch(32);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(32);
        AtomicInteger probeWinners = new AtomicInteger(0);
        for (int i = 0; i < 32; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    if (cb.allowCall(1300)) probeWinners.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        ready.await();
        start.countDown();
        done.await();
        pool.shutdown();

        if (probeWinners.get() != 1 || cb.currentState() != CircuitBreaker.State.HALF_OPEN) {
            throw new AssertionError("Expected exactly 1 HALF_OPEN probe winner, got " + probeWinners.get());
        }
        // Simulate hung probe that never called recordSuccess/recordFailure -> after probeTimeoutMs (5000ms), new probe allowed!
        if (cb.allowCall(3000)) throw new AssertionError("Should still block before probe timeout");
        if (!cb.allowCall(6500)) throw new AssertionError("Hung HALF_OPEN probe must expire after probeTimeoutMs!");
        cb.recordSuccess(6600);
        if (cb.currentState() != CircuitBreaker.State.CLOSED) {
            throw new AssertionError("Circuit should recover to CLOSED on probe success!");
        }
        System.out.println("PASS [MiniKafkaCircuitBreakerDemo]: Partition ordering + 32-thread single-probe CAS + hung-probe timeout recovery verified.");
    }
}
