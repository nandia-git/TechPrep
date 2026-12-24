package lld.payment;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

enum PaymentState { INITIATED, AUTHORIZED, CAPTURED, FAILED, REFUNDED }

record PaymentReceipt(String paymentId, String idempotencyKey, long amountPaise, PaymentState state) {}

class PaymentOrchestrator {
    private static final Map<PaymentState, Set<PaymentState>> LEGAL_TRANSITIONS = Map.of(
        PaymentState.INITIATED, Set.of(PaymentState.AUTHORIZED, PaymentState.FAILED),
        PaymentState.AUTHORIZED, Set.of(PaymentState.CAPTURED, PaymentState.REFUNDED, PaymentState.FAILED),
        PaymentState.CAPTURED, Set.of(PaymentState.REFUNDED),
        PaymentState.FAILED, Set.of(),
        PaymentState.REFUNDED, Set.of()
    );

    private record IdempotencyEntry(long amountPaise, CompletableFuture<PaymentReceipt> future) {}

    private final ConcurrentHashMap<String, IdempotencyEntry> idempotencyStore = new ConcurrentHashMap<>();
    private final AtomicInteger bankChargeCalls = new AtomicInteger(0);

    // Exactly-once execution per idempotencyKey + Stripe-style 422 payload mismatch check!
    public PaymentReceipt processPayment(String idempotencyKey, long amountPaise, boolean simulateCaptureFailure) {
        if (amountPaise <= 0) throw new IllegalArgumentException("amountPaise must be > 0");
        IdempotencyEntry fresh = new IdempotencyEntry(amountPaise, new CompletableFuture<>());
        IdempotencyEntry existing = idempotencyStore.putIfAbsent(idempotencyKey, fresh);
        if (existing != null) {
            // Stripe/Razorpay invariant: reusing an idempotency key with a DIFFERENT payload MUST fail fast (HTTP 422)!
            if (existing.amountPaise() != amountPaise) {
                throw new IllegalArgumentException(
                    "Idempotency key '" + idempotencyKey + "' reused with mismatched amount: expected "
                        + existing.amountPaise() + ", got " + amountPaise
                );
            }
            return existing.future().join();
        }

        String payId = "PAY-" + UUID.randomUUID().toString().substring(0, 8);
        boolean bankCalled = false;
        try {
            PaymentState state = PaymentState.INITIATED;

            // Step 1: Authorize with bank
            bankCalled = true;
            bankChargeCalls.incrementAndGet();
            state = transition(state, PaymentState.AUTHORIZED);

            // Step 2: Capture (with Saga compensation rollback if capture fails)
            if (simulateCaptureFailure) {
                state = transition(state, PaymentState.REFUNDED); // Compensate authorization hold!
            } else {
                state = transition(state, PaymentState.CAPTURED);
            }

            PaymentReceipt receipt = new PaymentReceipt(payId, idempotencyKey, amountPaise, state);
            fresh.future().complete(receipt);
            return receipt;
        } catch (RuntimeException ex) {
            if (!bankCalled) {
                // Safe to evict ONLY if external bank side-effect never started!
                idempotencyStore.remove(idempotencyKey, fresh);
                fresh.future().completeExceptionally(ex);
            } else {
                // Bank was already called: NEVER evict key (prevents double-charge on retry); record FAILED receipt!
                PaymentReceipt failedReceipt = new PaymentReceipt(payId, idempotencyKey, amountPaise, PaymentState.FAILED);
                fresh.future().complete(failedReceipt);
            }
            throw ex;
        }
    }

    private PaymentState transition(PaymentState from, PaymentState to) {
        if (!LEGAL_TRANSITIONS.getOrDefault(from, Set.of()).contains(to)) {
            throw new IllegalStateException("Illegal transition: " + from + " -> " + to);
        }
        return to;
    }

    public int bankChargeCalls() { return bankChargeCalls.get(); }
}

public class PaymentStateMachineDemo {
    public static void main(String[] args) throws InterruptedException {
        PaymentOrchestrator orchestrator = new PaymentOrchestrator();

        // 1. 25 concurrent retries with the SAME idempotencyKey -> Bank must be charged ONCE!
        ExecutorService pool = Executors.newFixedThreadPool(25);
        CountDownLatch ready = new CountDownLatch(25);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(25);
        Set<String> paymentIds = ConcurrentHashMap.newKeySet();

        for (int i = 0; i < 25; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    PaymentReceipt r = orchestrator.processPayment("idem-order-999", 499_00L, false);
                    paymentIds.add(r.paymentId());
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

        if (orchestrator.bankChargeCalls() != 1 || paymentIds.size() != 1) {
            throw new AssertionError("Idempotency failed! bankCalls=" + orchestrator.bankChargeCalls());
        }

        // 2. Payload mismatch on same idempotencyKey MUST throw IllegalArgumentException (HTTP 422)!
        try {
            orchestrator.processPayment("idem-order-999", 999_00L, false);
            throw new AssertionError("Expected 422 mismatch exception for altered amountPaise!");
        } catch (IllegalArgumentException expected) { /* ok */ }

        // 3. Saga compensation on capture failure
        PaymentReceipt compensated = orchestrator.processPayment("idem-fail-1", 100_00L, true);
        if (compensated.state() != PaymentState.REFUNDED) {
            throw new AssertionError("Expected Saga compensation to REFUNDED");
        }
        System.out.println("PASS [PaymentStateMachineDemo]: 25 concurrent retries -> 1 charge; 422 mismatch check + Saga compensation verified.");
    }
}
