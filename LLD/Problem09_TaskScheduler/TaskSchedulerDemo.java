package lld.scheduler;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

// DAG Task Orchestrator: Task C executes ONLY after all upstream dependencies complete!
class DagTaskScheduler {
    private final ExecutorService workers;
    private final Map<String, Runnable> tasks = new HashMap<>();
    private final Map<String, List<String>> downstream = new HashMap<>();
    private final Map<String, AtomicInteger> inDegree = new HashMap<>();

    DagTaskScheduler(int threads) {
        this.workers = Executors.newFixedThreadPool(threads);
    }

    public void addTask(String id, Runnable action) {
        tasks.put(id, action);
        downstream.putIfAbsent(id, new ArrayList<>());
        inDegree.putIfAbsent(id, new AtomicInteger(0));
    }

    public void addDependency(String upstreamId, String downstreamId) {
        downstream.computeIfAbsent(upstreamId, k -> new ArrayList<>()).add(downstreamId);
        inDegree.computeIfAbsent(downstreamId, k -> new AtomicInteger(0)).incrementAndGet();
    }

    public void executeAll() throws InterruptedException {
        int total = tasks.size();
        CountDownLatch allDone = new CountDownLatch(total);
        AtomicInteger completed = new AtomicInteger(0);

        List<String> roots = new ArrayList<>();
        for (var e : inDegree.entrySet()) {
            if (e.getValue().get() == 0) roots.add(e.getKey());
        }
        if (roots.isEmpty() && total > 0) {
            throw new IllegalStateException("Cycle detected in task DAG!");
        }

        for (String root : roots) {
            submitTask(root, allDone, completed);
        }
        if (!allDone.await(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("DAG execution timed out (possible cycle or failure)");
        }
        if (completed.get() != total) {
            throw new IllegalStateException("Not all tasks completed: " + completed.get() + "/" + total);
        }
    }

    private void submitTask(String taskId, CountDownLatch allDone, AtomicInteger completed) {
        workers.submit(() -> {
            try {
                tasks.get(taskId).run();
                completed.incrementAndGet();
                for (String next : downstream.getOrDefault(taskId, List.of())) {
                    if (inDegree.get(next).decrementAndGet() == 0) {
                        submitTask(next, allDone, completed);
                    }
                }
            } finally {
                allDone.countDown();
            }
        });
    }

    public void shutdown() { workers.shutdown(); }
}

public class TaskSchedulerDemo {
    public static void main(String[] args) throws InterruptedException {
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
        dag.shutdown();

        int idxInvoice = order.indexOf("BUILD_INVOICE");
        int idxEmail = order.indexOf("SEND_EMAIL");
        if (idxInvoice < order.indexOf("FETCH_USER") || idxInvoice < order.indexOf("FETCH_ORDERS") || idxEmail < idxInvoice) {
            throw new AssertionError("DAG dependency order violated: " + order);
        }
        System.out.println("PASS [TaskSchedulerDemo]: Parallel DAG execution respected all dependencies -> " + order);
    }
}
