package lld.ratelimiter;

import java.time.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

interface RateLimiter {
    boolean allowRequest(String clientId);
}

// Lock-free CAS Token Bucket per client (zero global locks!)
class TokenBucketRateLimiter implements RateLimiter {
    private record BucketState(double tokens, long lastRefillNanos) {}

    private final double capacity;
    private final double refillPerNano;
    private final ConcurrentHashMap<String, AtomicReference<BucketState>> buckets = new ConcurrentHashMap<>();

    TokenBucketRateLimiter(double capacity, double refillPerSecond) {
        this.capacity = capacity;
        this.refillPerNano = refillPerSecond / 1_000_000_000.0;
    }

    @Override
    public boolean allowRequest(String clientId) {
        AtomicReference<BucketState> ref = buckets.computeIfAbsent(
            clientId, k -> new AtomicReference<>(new BucketState(capacity, System.nanoTime()))
        );
        while (true) {
            BucketState cur = ref.get();
            // Read System.nanoTime() INSIDE the CAS loop and clamp monotonic >= cur.lastRefillNanos()
            // so a preempted thread retrying CAS can NEVER rewind lastRefillNanos backwards!
            long now = Math.max(cur.lastRefillNanos(), System.nanoTime());
            double elapsed = now - cur.lastRefillNanos();
            double refilled = Math.min(capacity, cur.tokens() + elapsed * refillPerNano);
            if (refilled < 1.0) {
                return false;
            }
            BucketState next = new BucketState(refilled - 1.0, now);
            if (ref.compareAndSet(cur, next)) {
                return true;
            }
            // CAS contention -> retry immediately with fresh monotonic timestamp
        }
    }
}

public class RateLimiterDemo {
    public static void main(String[] args) throws InterruptedException {
        // Capacity = 10 burst, slow refill (0.001/sec) so exact 10 of 50 simultaneous requests must pass
        RateLimiter limiter = new TokenBucketRateLimiter(10, 0.001);
        int threads = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger allowed = new AtomicInteger(0);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    if (limiter.allowRequest("tenant-razorpay")) allowed.incrementAndGet();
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

        if (allowed.get() != 10) {
            throw new AssertionError("Expected exactly 10 allowed, got " + allowed.get());
        }
        System.out.println("PASS [RateLimiterDemo]: Lock-free CAS TokenBucket allowed exactly 10/50 simultaneous requests.");
    }
}
