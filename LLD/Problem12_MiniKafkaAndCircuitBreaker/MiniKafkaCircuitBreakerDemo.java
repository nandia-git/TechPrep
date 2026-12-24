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

// Resilience4j-style Lock-Free Circuit Breaker (CLOSED -> OPEN -> HALF_OPEN)
class CircuitBreaker {
    enum State { CLOSED, OPEN, HALF_OPEN }

    private final int failureThreshold;
    private final long openCooldownMs;
    private final AtomicReference<State> state = new AtomicReference<>(State.CLOSED);
    private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
    private volatile long openedAtMs = 0;

    CircuitBreaker(int failureThreshold, long openCooldownMs) {
        this.failureThreshold = failureThreshold;
        this.openCooldownMs = openCooldownMs;
    }

    public boolean allowCall(long nowMs) {
        State cur = state.get();
        if (cur == State.CLOSED) return true;
        if (cur == State.OPEN && (nowMs - openedAtMs) >= openCooldownMs) {
            return state.compareAndSet(State.OPEN, State.HALF_OPEN); // Exactly 1 probe request allowed!
        }
        return false;
    }

    public void recordSuccess() {
        consecutiveFailures.set(0);
        state.set(State.CLOSED);
    }

    public void recordFailure(long nowMs) {
        if (consecutiveFailures.incrementAndGet() >= failureThreshold || state.get() == State.HALF_OPEN) {
            openedAtMs = nowMs;
            state.set(State.OPEN);
        }
    }

    public State currentState() { return state.get(); }
}

public class MiniKafkaCircuitBreakerDemo {
    public static void main(String[] args) {
        // 1. Mini-Kafka test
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

        // 2. Circuit Breaker test
        CircuitBreaker cb = new CircuitBreaker(2, 1000);
        cb.recordFailure(100);
        cb.recordFailure(200);
        if (cb.currentState() != CircuitBreaker.State.OPEN || cb.allowCall(500)) {
            throw new AssertionError("Circuit should be OPEN and fast-failing!");
        }
        if (!cb.allowCall(1300) || cb.currentState() != CircuitBreaker.State.HALF_OPEN) {
            throw new AssertionError("Expected single HALF_OPEN probe after cooldown!");
        }
        cb.recordSuccess();
        if (cb.currentState() != CircuitBreaker.State.CLOSED) {
            throw new AssertionError("Circuit should recover to CLOSED on probe success!");
        }
        System.out.println("PASS [MiniKafkaCircuitBreakerDemo]: Partition ordering + offset commit + CircuitBreaker CLOSED/OPEN/HALF_OPEN verified.");
    }
}
