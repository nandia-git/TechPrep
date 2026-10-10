import java.util.Arrays;

/**
 * ============================================================================
 * Problem 04: Min Cost Climbing Stairs (LeetCode 746 - Easy)
 * Pattern 01: 1D Dynamic Programming / Linear Recurrence
 * ============================================================================
 *
 * Problem Statement:
 * You are given an integer array cost where cost[i] is the cost of the i-th step
 * on a staircase. Once you pay the cost, you can either climb one or two steps.
 * You can either start from the step with index 0, or the step with index 1.
 * Return the minimum cost to reach the top of the floor.
 *
 * Implementations included:
 * 1. minCostClimbingStairsSpaceOptimized: User's Canonical O(n) Time, O(1) Space
 * 2. minCostClimbingStairsTabulation: Bottom-Up Tabulation (O(n) Time, O(n) Space)
 * 3. minCostClimbingStairsMemoization: Top-Down Memoization (O(n) Time, O(n) Space)
 * 4. minCostClimbingStairsRecursion: Pure Recursion (O(2^n) Time, O(n) Stack)
 * 5. minCostClimbingStairsForward: Forward-Leaving Perspective (O(n) Time, O(1) Space)
 * 6. minCostClimbingStairsWithTrace: Step-by-step visual trace for interview explanation
 * ============================================================================
 */
public class MinCostClimbingStairs {

    // -------------------------------------------------------------------------
    // Approach 1: User's Space-Optimized Solution (O(n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    // State: dp[i] = min cost to REACH step i.
    // Target: dp[cost.length] (top of floor).
    // dp[i] depends only on prev1 = dp[i - 1] and prev2 = dp[i - 2].
    public static int minCostClimbingStairsSpaceOptimized(int[] cost) {
        int prev2 = 0; // dp[0] = 0 (free to start here)
        int prev1 = 0; // dp[1] = 0 (free to start here)

        for (int i = 2; i <= cost.length; i++) {
            int curr = Math.min(
                prev1 + cost[i - 1],
                prev2 + cost[i - 2]
            );
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Bottom-Up Tabulation (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    public static int minCostClimbingStairsTabulation(int[] cost) {
        int n = cost.length;
        int[] dp = new int[n + 1];
        dp[0] = 0;
        dp[1] = 0;

        for (int i = 2; i <= n; i++) {
            dp[i] = Math.min(
                dp[i - 1] + cost[i - 1],
                dp[i - 2] + cost[i - 2]
            );
        }

        return dp[n];
    }

    // -------------------------------------------------------------------------
    // Approach 3: Top-Down Memoization (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    public static int minCostClimbingStairsMemoization(int[] cost) {
        int[] dp = new int[cost.length + 1];
        Arrays.fill(dp, -1);
        return memoHelper(cost.length, cost, dp);
    }

    private static int memoHelper(int index, int[] cost, int[] dp) {
        if (index <= 1) return 0;
        if (dp[index] != -1) return dp[index];

        return dp[index] = Math.min(
            cost[index - 1] + memoHelper(index - 1, cost, dp),
            cost[index - 2] + memoHelper(index - 2, cost, dp)
        );
    }

    // -------------------------------------------------------------------------
    // Approach 4: Pure Recursion (O(2^n) Time, O(n) Stack Space)
    // -------------------------------------------------------------------------
    public static int minCostClimbingStairsRecursion(int[] cost) {
        return recurHelper(cost.length, cost);
    }

    private static int recurHelper(int index, int[] cost) {
        if (index <= 1) return 0;

        return Math.min(
            cost[index - 1] + recurHelper(index - 1, cost),
            cost[index - 2] + recurHelper(index - 2, cost)
        );
    }

    // -------------------------------------------------------------------------
    // Approach 5: Forward-Leaving Perspective (O(n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    // State: dp[i] = min cost to reach top starting FROM step i.
    // dp[i] = cost[i] + min(dp[i + 1], dp[i + 2]).
    public static int minCostClimbingStairsForward(int[] cost) {
        int n = cost.length;
        int next2 = cost[n - 1]; // From step n-1, pay cost[n-1] and jump 1 step to top
        int next1 = cost[n - 2]; // From step n-2, pay cost[n-2] and jump 2 steps to top

        for (int i = n - 3; i >= 0; i--) {
            int curr = cost[i] + Math.min(next1, next2);
            next2 = next1;
            next1 = curr;
        }

        return Math.min(next1, next2);
    }

    // -------------------------------------------------------------------------
    // Visual Step-by-Step Decision Tracer
    // -------------------------------------------------------------------------
    public static void minCostClimbingStairsWithTrace(int[] cost) {
        System.out.println("============================================================================");
        System.out.printf("Visual Decision Trace for cost = %s (n = %d)%n", Arrays.toString(cost), cost.length);
        System.out.println("============================================================================");

        int prev2 = 0;
        int prev1 = 0;
        System.out.println("[Base Case i=0] Start at step 0 -> dp[0] = $0");
        System.out.println("[Base Case i=1] Start at step 1 -> dp[1] = $0");

        for (int i = 2; i <= cost.length; i++) {
            int fromPrev1 = prev1 + cost[i - 1];
            int fromPrev2 = prev2 + cost[i - 2];
            int curr = Math.min(fromPrev1, fromPrev2);

            String stepName = (i == cost.length) ? "Top of Floor" : ("Step " + i);
            String choice = (fromPrev1 <= fromPrev2)
                ? String.format("Step %d (prev1=$%d + cost[$%d] = $%d)", i - 1, prev1, cost[i - 1], fromPrev1)
                : String.format("Step %d (prev2=$%d + cost[$%d] = $%d)", i - 2, prev2, cost[i - 2], fromPrev2);

            System.out.printf("[Landing at %-12s] From %-32s -> Min Cost = $%d%n", stepName, choice, curr);

            prev2 = prev1;
            prev1 = curr;
        }

        System.out.printf("==> Final Minimum Cost: $%d%n%n", prev1);
    }

    // -------------------------------------------------------------------------
    // Test Harness & Runner
    // -------------------------------------------------------------------------
    static class TestCase {
        String name;
        int[] cost;
        int expected;
        boolean skipRecursion;

        TestCase(String name, int[] cost, int expected, boolean skipRecursion) {
            this.name = name;
            this.cost = cost;
            this.expected = expected;
            this.skipRecursion = skipRecursion;
        }
    }

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 04: Min Cost Climbing Stairs (LeetCode 746 - Easy)");
        System.out.println(" Verification Test Suite across All Paradigms");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. LeetCode Example 1
            new TestCase("LC Ex 1: [10, 15, 20]", new int[]{10, 15, 20}, 15, false),

            // 2. LeetCode Example 2
            new TestCase("LC Ex 2: [1, 100, 1, 1, 1, 100, 1, 1, 100, 1]",
                    new int[]{1, 100, 1, 1, 1, 100, 1, 1, 100, 1}, 6, false),

            // 3. Exactly 2 steps: first step cheaper
            new TestCase("2 Steps (First Cheaper): [1, 2]", new int[]{1, 2}, 1, false),

            // 4. Exactly 2 steps: second step cheaper
            new TestCase("2 Steps (Second Cheaper): [2, 1]", new int[]{2, 1}, 1, false),

            // 5. Exactly 2 steps: equal costs
            new TestCase("2 Steps Equal: [5, 5]", new int[]{5, 5}, 5, false),

            // 6. All equal values: [10, 10, 10, 10] -> start at 1, jump 2 -> cost 20
            new TestCase("All Equal: [10, 10, 10, 10]", new int[]{10, 10, 10, 10}, 20, false),

            // 7. All zeroes: 0 cost to reach top
            new TestCase("All Zeroes: [0, 0, 0, 0]", new int[]{0, 0, 0, 0}, 0, false),

            // 8. Alternating spikes: [0, 100, 0, 100, 0] -> jump over all 100s -> cost 0
            new TestCase("Alternating Spikes: [0, 100, 0, 100, 0]", new int[]{0, 100, 0, 100, 0}, 0, false),

            // 9. Strictly increasing: [1, 2, 3, 4, 5] -> start 1 (cost 2) -> jump to 3 (cost 4) -> top = 6
            new TestCase("Strictly Increasing: [1, 2, 3, 4, 5]", new int[]{1, 2, 3, 4, 5}, 6, false),

            // 10. Strictly decreasing: [5, 4, 3, 2, 1] -> start 1 (cost 4) -> jump to 3 (cost 2) -> top = 6
            new TestCase("Strictly Decreasing: [5, 4, 3, 2, 1]", new int[]{5, 4, 3, 2, 1}, 6, false),

            // 11. Large values
            new TestCase("Large Values: [999, 999]", new int[]{999, 999}, 999, false),

            // 12. Skip single middle hazard: [1, 1000, 1] -> start 0 (cost 1) -> jump to 2 (cost 1) -> top = 2
            new TestCase("Middle Hazard: [1, 1000, 1]", new int[]{1, 1000, 1}, 2, false),

            // 13. Large stress test (1,000 stairs) - skips recursion to avoid TLE
            buildLargeStressTest()
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];

            int spaceRes = minCostClimbingStairsSpaceOptimized(tc.cost);
            int tabRes = minCostClimbingStairsTabulation(tc.cost);
            int memoRes = minCostClimbingStairsMemoization(tc.cost);
            int fwdRes = minCostClimbingStairsForward(tc.cost);
            int recRes = tc.skipRecursion ? tc.expected : minCostClimbingStairsRecursion(tc.cost);

            boolean pass = (spaceRes == tc.expected)
                    && (tabRes == tc.expected)
                    && (memoRes == tc.expected)
                    && (fwdRes == tc.expected)
                    && (recRes == tc.expected);

            if (pass) {
                passed++;
                System.out.printf("Test %2d: [PASS] %-42s => Result: $%d%n", (i + 1), tc.name, spaceRes);
            } else {
                failed++;
                System.out.printf("Test %2d: [FAIL] %-42s => Expected: $%d, Space:%d, Tab:%d, Memo:%d, Fwd:%d%n",
                        (i + 1), tc.name, tc.expected, spaceRes, tabRes, memoRes, fwdRes);
            }
        }

        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%s)%n", passed, tests.length,
                failed == 0 ? "100% PASS - ALL IMPLEMENTATIONS VERIFIED" : "FAILURES DETECTED");
        System.out.println("============================================================================");

        // Visual traces
        minCostClimbingStairsWithTrace(new int[]{10, 15, 20});
        minCostClimbingStairsWithTrace(new int[]{1, 100, 1, 1, 1, 100, 1, 1, 100, 1});
    }

    private static TestCase buildLargeStressTest() {
        int n = 1000;
        int[] arr = new int[n];
        // Alternating 1 and 100 -> optimal picks all 1s at even indices: 500 * 1 = 500
        for (int i = 0; i < n; i++) {
            arr[i] = (i % 2 == 0) ? 1 : 100;
        }
        return new TestCase("Large Array: 1000 alternating stairs (1 and 100)", arr, 500, true);
    }
}
