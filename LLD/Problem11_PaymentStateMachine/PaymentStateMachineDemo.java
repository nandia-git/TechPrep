package lld.payment;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

enum PaymentState { INITIATED, AUTHORIZED, CAPTURED, FAILED, REFUNDED }

record PaymentReceipt(String paymentId, String idempotencyKey, long amountPaise, PaymentState state) {}

class PaymentOrchestrator {
    private static final Map<PaymentState, Set<PaymentState>> LEGAL_TRANSITIONS = Map.of(
        PaymentState.INITIATED, Set.of(PaymentState.AUTHORIZED, PaymentState.FAILED),
        PaymentState.AUTHORIZED, Set.of(PaymentState.CAPTURED, PaymentState.REFUNDED),
        PaymentState.CAPTURED, Set.of(PaymentState.REFUNDED),
        PaymentState.FAILED, Set.of(),
        PaymentState.REFUNDED, Set.of()
    );

    private final ConcurrentHashMap<String, CompletableFuture<PaymentReceipt>> idempotencyStore = new ConcurrentHashMap<>();
    private final AtomicInteger bankChargeCalls = new AtomicInteger(0);

    // Exactly-once execution per idempotencyKey even under concurrent network retries!
    public PaymentReceipt processPayment(String idempotencyKey, long amountPaise, boolean simulateCaptureFailure) {
        CompletableFuture<PaymentReceipt> promise = new CompletableFuture<>();
        CompletableFuture<PaymentReceipt> existing = idempotencyStore.putIfAbsent(idempotencyKey, promise);
        if (existing != null) {
            return existing.join(); // Return cached result from the first request without double-charging!
        }

        try {
            String payId = "PAY-" + UUID.randomUUID().toString().substring(0, 8);
            PaymentState state = PaymentState.INITIATED;

            // Step 1: Authorize with bank
            bankChargeCalls.incrementAndGet();
            state = transition(state, PaymentState.AUTHORIZED);

            // Step 2: Capture (with Saga compensation rollback if capture fails)
            if (simulateCaptureFailure) {
                state = transition(state, PaymentState.REFUNDED); // Compensate authorization hold!
            } else {
                state = transition(state, PaymentState.CAPTURED);
            }

            PaymentReceipt receipt = new PaymentReceipt(payId, idempotencyKey, amountPaise, state);
            promise.complete(receipt);
            return receipt;
        } catch (RuntimeException ex) {
            idempotencyStore.remove(idempotencyKey, promise);
            promise.completeExceptionally(ex);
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

        // 25 concurrent retries with the SAME idempotencyKey -> Bank must be charged ONCE!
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
        PaymentReceipt compensated = orchestrator.processPayment("idem-fail-1", 100_00L, true);
        if (compensated.state() != PaymentState.REFUNDED) {
            throw new AssertionError("Expected Saga compensation to REFUNDED");
        }
        System.out.println("PASS [PaymentStateMachineDemo]: 25 concurrent retries -> 1 bank charge; Saga compensation verified.");
    }
}
