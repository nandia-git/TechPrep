package lld.scheduler;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

// DAG Task Orchestrator: Kahn's full-graph cycle detection, reusable executeAll(), and fail-fast error propagation!
class DagTaskScheduler {
    private final ExecutorService workers;
    private final Map<String, Runnable> tasks = new HashMap<>();
    private final Map<String, List<String>> downstream = new HashMap<>();
    private final Map<String, Integer> baseInDegree = new HashMap<>();

    DagTaskScheduler(int threads) {
        this.workers = Executors.newFixedThreadPool(threads);
    }

    public void addTask(String id, Runnable action) {
        tasks.put(id, Objects.requireNonNull(action));
        downstream.putIfAbsent(id, new ArrayList<>());
        baseInDegree.putIfAbsent(id, 0);
    }

    public void addDependency(String upstreamId, String downstreamId) {
        if (!tasks.containsKey(upstreamId) || !tasks.containsKey(downstreamId)) {
            throw new IllegalArgumentException("Both tasks must be registered before adding dependency");
        }
        downstream.get(upstreamId).add(downstreamId);
        baseInDegree.merge(downstreamId, 1, Integer::sum);
    }

    // Full Kahn's topological sort catches BOTH whole-graph cycles AND disconnected sub-graph cycles (e.g. A + B<->C)!
    private void validateAcyclic() {
        Map<String, Integer> deg = new HashMap<>(baseInDegree);
        Deque<String> q = new ArrayDeque<>();
        for (var e : deg.entrySet()) {
            if (e.getValue() == 0) q.add(e.getKey());
        }
        int visited = 0;
        while (!q.isEmpty()) {
            String cur = q.poll();
            visited++;
            for (String nxt : downstream.getOrDefault(cur, List.of())) {
                int rem = deg.merge(nxt, -1, Integer::sum);
                if (rem == 0) q.add(nxt);
            }
        }
        if (visited != tasks.size()) {
            throw new IllegalStateException("Cycle detected in task DAG! (visited " + visited + "/" + tasks.size() + ")");
        }
    }

    public void executeAll() throws InterruptedException {
        int total = tasks.size();
        if (total == 0) return;
        validateAcyclic();

        // Fresh per-run in-degree map makes executeAll() safely reusable across multiple runs!
        Map<String, AtomicInteger> runInDegree = new HashMap<>();
        List<String> roots = new ArrayList<>();
        for (var e : baseInDegree.entrySet()) {
            runInDegree.put(e.getKey(), new AtomicInteger(e.getValue()));
            if (e.getValue() == 0) roots.add(e.getKey());
        }

        CompletableFuture<Void> completion = new CompletableFuture<>();
        AtomicInteger remaining = new AtomicInteger(total);

        for (String root : roots) {
            submitTask(root, runInDegree, remaining, completion);
        }

        try {
            completion.get(10, TimeUnit.SECONDS);
        } catch (ExecutionException ee) {
            Throwable cause = ee.getCause();
            if (cause instanceof RuntimeException re) throw re;
            throw new RuntimeException("DAG task failed", cause);
        } catch (TimeoutException te) {
            throw new IllegalStateException("DAG execution timed out", te);
        }
    }

    private void submitTask(
        String taskId,
        Map<String, AtomicInteger> runInDegree,
        AtomicInteger remaining,
        CompletableFuture<Void> completion
    ) {
        if (completion.isDone()) return;
        workers.submit(() -> {
            if (completion.isDone()) return;
            try {
                tasks.get(taskId).run();
                if (remaining.decrementAndGet() == 0) {
                    completion.complete(null);
                    return;
                }
                for (String next : downstream.getOrDefault(taskId, List.of())) {
                    if (runInDegree.get(next).decrementAndGet() == 0) {
                        submitTask(next, runInDegree, remaining, completion);
                    }
                }
            } catch (Throwable t) {
                // Fail-fast immediately instead of hanging until timeout!
                completion.completeExceptionally(t);
            }
        });
    }

    public void shutdown() { workers.shutdown(); }
}

public class TaskSchedulerDemo {
    public static void main(String[] args) throws InterruptedException {
        // 1. Happy path + reusable executeAll()
        DagTaskScheduler dag = new DagTaskScheduler(4);
        List<String> order = Collections.synchronizedList(new ArrayList<>());
        dag.addTask("FETCH_USER", () -> order.add("FETCH_USER"));
        dag.addTask("FETCH_ORDERS", () -> order.add("FETCH_ORDERS"));
        dag.addTask("BUILD_INVOICE", () -> order.add("BUILD_INVOICE"));
        dag.addTask("SEND_EMAIL", () -> order.add("SEND_EMAIL"));
        dag.addDependency("FETCH_USER", "BUILD_INVOICE");
        dag.addDependency("FETCH_ORDERS", "BUILD_INVOICE");
        dag.addDependency("BUILD_INVOICE", "SEND_EMAIL");

        dag.executeAll();
        int idxInvoice = order.indexOf("BUILD_INVOICE");
        int idxEmail = order.indexOf("SEND_EMAIL");
        if (idxInvoice < order.indexOf("FETCH_USER") || idxInvoice < order.indexOf("FETCH_ORDERS") || idxEmail < idxInvoice) {
            throw new AssertionError("DAG dependency order violated: " + order);
        }
        order.clear();
        dag.executeAll(); // Reusability check!
        if (order.size() != 4) throw new AssertionError("Second executeAll() run failed!");
        dag.shutdown();

        // 2. Disconnected cycle detection: valid root A + disconnected cycle B <-> C MUST throw immediately!
        DagTaskScheduler cyclic = new DagTaskScheduler(2);
        cyclic.addTask("A", () -> {});
        cyclic.addTask("B", () -> {});
        cyclic.addTask("C", () -> {});
        cyclic.addDependency("B", "C");
        cyclic.addDependency("C", "B");
        try {
            cyclic.executeAll();
            throw new AssertionError("Disconnected cycle B<->C was not detected!");
        } catch (IllegalStateException expected) { /* ok */ }
        cyclic.shutdown();

        // 3. Fail-fast on task exception (must return in < 1s, never hang 10s!)
        DagTaskScheduler failing = new DagTaskScheduler(2);
        failing.addTask("STEP1", () -> { throw new RuntimeException("DB timeout"); });
        failing.addTask("STEP2", () -> {});
        failing.addDependency("STEP1", "STEP2");
        long t0 = System.currentTimeMillis();
        try {
            failing.executeAll();
            throw new AssertionError("Expected fail-fast RuntimeException!");
        } catch (RuntimeException expected) {
            long elapsed = System.currentTimeMillis() - t0;
            if (elapsed > 2000) throw new AssertionError("Fail-fast hung for " + elapsed + "ms!");
        }
        failing.shutdown();

        System.out.println("PASS [TaskSchedulerDemo]: Parallel DAG + reusability + disconnected-cycle detection + fail-fast verified.");
    }
}
