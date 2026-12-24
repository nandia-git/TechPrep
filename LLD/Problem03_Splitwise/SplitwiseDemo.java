package lld.splitwise;

import java.util.*;

enum SplitType { EQUAL, EXACT, PERCENT }

record SplitInput(String userId, long value) {} // exact paise or basis points (10000 = 100%)
record Settlement(String fromUser, String toUser, long amountPaise) {}

interface SplitStrategy {
    Map<String, Long> computeShares(long totalPaise, List<SplitInput> inputs);
}

class EqualSplitStrategy implements SplitStrategy {
    @Override
    public Map<String, Long> computeShares(long totalPaise, List<SplitInput> inputs) {
        int n = inputs.size();
        long base = totalPaise / n;
        long rem = totalPaise % n;
        Map<String, Long> shares = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            // Distribute remainder paise deterministically so sum == totalPaise strictly!
            shares.put(inputs.get(i).userId(), base + (i < rem ? 1 : 0));
        }
        return shares;
    }
}

class ExactSplitStrategy implements SplitStrategy {
    @Override
    public Map<String, Long> computeShares(long totalPaise, List<SplitInput> inputs) {
        long sum = 0;
        Map<String, Long> shares = new LinkedHashMap<>();
        for (SplitInput in : inputs) {
            if (in.value() < 0) throw new IllegalArgumentException("Negative split");
            sum += in.value();
            shares.merge(in.userId(), in.value(), Long::sum);
        }
        if (sum != totalPaise) throw new IllegalArgumentException("Exact splits do not sum to total");
        return shares;
    }
}

class PercentSplitStrategy implements SplitStrategy {
    @Override
    public Map<String, Long> computeShares(long totalPaise, List<SplitInput> inputs) {
        long bpsSum = 0;
        for (SplitInput in : inputs) {
            if (in.value() < 0) throw new IllegalArgumentException("Negative percentage bps");
            bpsSum += in.value();
        }
        if (bpsSum != 10_000L) {
            throw new IllegalArgumentException("Percent basis points must sum to 10000 (100.00%), got " + bpsSum);
        }
        Map<String, Long> shares = new LinkedHashMap<>();
        long allocated = 0;
        for (SplitInput in : inputs) {
            long share = (totalPaise * in.value()) / 10_000L;
            shares.merge(in.userId(), share, Long::sum);
            allocated += share;
        }
        // Distribute any integer-division remainder paise deterministically so sum == totalPaise strictly!
        long rem = totalPaise - allocated;
        for (int i = 0; i < inputs.size() && rem > 0; i++, rem--) {
            shares.merge(inputs.get(i).userId(), 1L, Long::sum);
        }
        return shares;
    }
}

class SplitwiseService {
    private final Map<SplitType, SplitStrategy> strategies = Map.of(
        SplitType.EQUAL, new EqualSplitStrategy(),
        SplitType.EXACT, new ExactSplitStrategy(),
        SplitType.PERCENT, new PercentSplitStrategy()
    );
    // netBalance > 0 means user is OWED money; < 0 means user OWES money
    private final Map<String, Long> netBalances = new HashMap<>();

    public synchronized void addExpense(String paidBy, long totalPaise, SplitType type, List<SplitInput> inputs) {
        if (totalPaise <= 0 || inputs.isEmpty()) throw new IllegalArgumentException("Invalid expense");
        Map<String, Long> shares = strategies.get(type).computeShares(totalPaise, inputs);
        netBalances.merge(paidBy, totalPaise, Long::sum);
        for (var e : shares.entrySet()) {
            netBalances.merge(e.getKey(), -e.getValue(), Long::sum);
        }
    }

    // Greedy Min-Cash-Flow Debt Simplification using Max-Heaps
    public synchronized List<Settlement> simplifyDebts() {
        record Node(String user, long amount) {}
        PriorityQueue<Node> creditors = new PriorityQueue<>((a, b) -> Long.compare(b.amount(), a.amount()));
        PriorityQueue<Node> debtors = new PriorityQueue<>((a, b) -> Long.compare(b.amount(), a.amount()));

        for (var e : netBalances.entrySet()) {
            if (e.getValue() > 0) creditors.add(new Node(e.getKey(), e.getValue()));
            else if (e.getValue() < 0) debtors.add(new Node(e.getKey(), -e.getValue()));
        }

        List<Settlement> plan = new ArrayList<>();
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            Node c = creditors.poll();
            Node d = debtors.poll();
            long settled = Math.min(c.amount(), d.amount());
            plan.add(new Settlement(d.user(), c.user(), settled));
            if (c.amount() > settled) creditors.add(new Node(c.user(), c.amount() - settled));
            if (d.amount() > settled) debtors.add(new Node(d.user(), d.amount() - settled));
        }
        return plan;
    }
}

public class SplitwiseDemo {
    public static void main(String[] args) {
        SplitwiseService sw = new SplitwiseService();
        // 100.00 INR (10000 paise) split equally among 3 people -> 3334, 3333, 3333 (zero paise lost!)
        sw.addExpense("Alice", 100_00L, SplitType.EQUAL, List.of(
            new SplitInput("Alice", 0), new SplitInput("Bob", 0), new SplitInput("Charlie", 0)
        ));
        sw.addExpense("Bob", 60_00L, SplitType.EXACT, List.of(
            new SplitInput("Alice", 20_00L), new SplitInput("Charlie", 40_00L)
        ));

        List<Settlement> plan = sw.simplifyDebts();
        long totalSettled = plan.stream().mapToLong(Settlement::amountPaise).sum();
        if (plan.size() > 2 || totalSettled != 73_33L) {
            throw new AssertionError("Unexpected settlement plan: " + plan);
        }
        // Verify PERCENT strategy (basis points: 10000 = 100%) with zero-paise-loss remainder handling
        SplitwiseService pctSvc = new SplitwiseService();
        pctSvc.addExpense("Alice", 100_01L, SplitType.PERCENT, List.of(
            new SplitInput("Alice", 3333), new SplitInput("Bob", 3333), new SplitInput("Charlie", 3334)
        ));
        List<Settlement> pctPlan = pctSvc.simplifyDebts();
        long pctTotal = pctPlan.stream().mapToLong(Settlement::amountPaise).sum();
        if (pctTotal != 66_67L) throw new AssertionError("Percent split paise mismatch: " + pctPlan);

        System.out.println("PASS [SplitwiseDemo]: EQUAL, EXACT & PERCENT zero-paise-loss splits + simplified debts -> " + plan);
    }
}
