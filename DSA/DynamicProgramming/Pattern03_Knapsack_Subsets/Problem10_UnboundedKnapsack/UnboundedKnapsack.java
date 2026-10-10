package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem10_UnboundedKnapsack;

import java.util.*;

/**
 * ============================================================================
 * Problem: Unbounded Knapsack (Knapsack with Duplicate Items)
 * Category: Dynamic Programming - Knapsack / Subsets (Unbounded Variant)
 * Difficulty: Medium
 * ============================================================================
 *
 * Problem Statement:
 * Given a set of n items, each having a weight wt[i] and a value val[i], and a
 * knapsack with capacity W. Find the maximum value you can put in the knapsack,
 * where each item can be chosen ANY number of times (infinite supply).
 *
 * 0/1 Knapsack vs. Unbounded Knapsack:
 * - 0/1 Knapsack: pick -> f(index - 1, W - wt[index])  [Item used once]
 * - Unbounded:    pick -> f(index,     W - wt[index])  [Item reused!]
 *
 * 1D DP Loop Invariant:
 * - 0/1 Knapsack: Loop BACKWARDS (W down to wt[i]) to preserve previous row state.
 * - Unbounded:    Loop FORWARDS  (wt[i] up to W) to naturally cascade infinite reuse!
 * ============================================================================
 */
public class UnboundedKnapsack {

    // ========================================================================
    // Implementation 1: User's Corrected Pure Recursion
    // Fixes: 1) wt[0] <= target inequality (was inverted)
    //        2) (target / wt[0]) * val[0] allows multiple copies at index 0
    // Time: O(2^(W / minWt)), Space: O(W / minWt) call stack
    // ========================================================================
    public int unboundedKnapsackRec(int[] wt, int[] val, int n, int W) {
        return maxHelperRec(n - 1, W, wt, val);
    }

    private int maxHelperRec(int index, int target, int[] wt, int[] val) {
        if (target == 0) return 0;
        if (index == 0) {
            // At index 0, take as many copies of item 0 as can fit:
            return (target / wt[0]) * val[0];
        }

        int notPick = maxHelperRec(index - 1, target, wt, val);
        int pick = 0;
        if (wt[index] <= target) {
            pick = val[index] + maxHelperRec(index, target - wt[index], wt, val);
        }

        return Math.max(notPick, pick);
    }

    // ========================================================================
    // Implementation 2: Top-Down 2D Memoization
    // Time: O(n * W), Space: O(n * W) + O(W) recursion stack
    // ========================================================================
    public int unboundedKnapsackMemo(int[] wt, int[] val, int n, int W) {
        int[][] dp = new int[n][W + 1];
        for (int[] row : dp) Arrays.fill(row, -1);
        return maxHelperMemo(n - 1, W, wt, val, dp);
    }

    private int maxHelperMemo(int index, int target, int[] wt, int[] val, int[][] dp) {
        if (target == 0) return 0;
        if (index == 0) {
            return (target / wt[0]) * val[0];
        }

        if (dp[index][target] != -1) return dp[index][target];

        int notPick = maxHelperMemo(index - 1, target, wt, val, dp);
        int pick = 0;
        if (wt[index] <= target) {
            pick = val[index] + maxHelperMemo(index, target - wt[index], wt, val, dp);
        }

        return dp[index][target] = Math.max(notPick, pick);
    }

    // ========================================================================
    // Implementation 3: 2D Bottom-Up Tabulation
    // Time: O(n * W), Space: O(n * W)
    // ========================================================================
    public int unboundedKnapsack2D(int[] wt, int[] val, int n, int W) {
        int[][] dp = new int[n][W + 1];

        // Base case: using only item 0
        for (int w = 0; w <= W; w++) {
            dp[0][w] = (w / wt[0]) * val[0];
        }

        for (int i = 1; i < n; i++) {
            for (int w = 0; w <= W; w++) {
                int notPick = dp[i - 1][w];
                int pick = (wt[i] <= w) ? val[i] + dp[i][w - wt[i]] : 0; // Same row i!
                dp[i][w] = Math.max(notPick, pick);
            }
        }

        return dp[n - 1][W];
    }

    // ========================================================================
    // Implementation 4: Clean Canonical 1D Space-Optimized DP (Staff Pick)
    // Traverses left-to-right (wt[i] up to W) to naturally accumulate reuse!
    // Time: O(n * W), Space: O(W)
    // ========================================================================
    public int unboundedKnapsack1D(int[] wt, int[] val, int n, int W) {
        int[] dp = new int[W + 1];

        for (int i = 0; i < n; i++) {
            // Forward loop allows repeated picks of item i
            for (int w = wt[i]; w <= W; w++) {
                dp[w] = Math.max(dp[w], val[i] + dp[w - wt[i]]);
            }
        }

        return dp[W];
    }

    // ========================================================================
    // Implementation 5: Reconstructing Chosen Items (Follow-Up)
    // Returns a map of (item index -> count of copies taken)
    // Time: O(n * W), Space: O(W)
    // ========================================================================
    public Map<Integer, Integer> reconstructItems(int[] wt, int[] val, int n, int W) {
        int[] dp = new int[W + 1];
        int[] lastItem = new int[W + 1];
        Arrays.fill(lastItem, -1);

        for (int i = 0; i < n; i++) {
            for (int w = wt[i]; w <= W; w++) {
                if (val[i] + dp[w - wt[i]] > dp[w]) {
                    dp[w] = val[i] + dp[w - wt[i]];
                    lastItem[w] = i;
                }
            }
        }

        Map<Integer, Integer> counts = new HashMap<>();
        int currW = W;
        while (currW > 0 && lastItem[currW] != -1) {
            int item = lastItem[currW];
            counts.put(item, counts.getOrDefault(item, 0) + 1);
            currW -= wt[item];
        }

        return counts;
    }

    // ========================================================================
    // Visual Trace Helper: Step-by-Step State Transition Tracer
    // ========================================================================
    public int unboundedKnapsackWithTrace(int[] wt, int[] val, int n, int W) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Capacity W: " + W);
        for (int i = 0; i < n; i++) {
            System.out.println("  Item " + i + ": weight = " + wt[i] + ", value = " + val[i]);
        }

        int[] dp = new int[W + 1];
        System.out.println("  Initial DP Table (all 0s): " + Arrays.toString(dp));

        for (int i = 0; i < n; i++) {
            System.out.println("  Processing Item " + i + " (wt=" + wt[i] + ", val=" + val[i] + "):");
            for (int w = wt[i]; w <= W; w++) {
                int oldVal = dp[w];
                int candidate = val[i] + dp[w - wt[i]];
                if (candidate > dp[w]) {
                    dp[w] = candidate;
                    System.out.println("    dp[" + w + "] updated: old(" + oldVal + ") -> max(" + oldVal + ", " + val[i] + " + dp[" + (w - wt[i]) + "](" + dp[w - wt[i]] + ")) = " + dp[w]);
                }
            }
            System.out.println("    DP State after Item " + i + ": " + Arrays.toString(dp));
        }

        System.out.println("  Final Maximum Value for Capacity " + W + ": " + dp[W]);
        System.out.println("  ================================================");
        return dp[W];
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        UnboundedKnapsack solver = new UnboundedKnapsack();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: Unbounded Knapsack (DP-23 / GeeksforGeeks)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.unboundedKnapsackWithTrace(new int[]{1, 2, 4, 3}, new int[]{5, 10, 4, 3}, 4, 10);
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: W=10, 10 copies of item 0 (wt=1, val=5)",
                new int[]{1, 2, 4, 3}, new int[]{5, 10, 4, 3}, 4, 10, 50),
            new TestCase("Example 2: W=8, combination of item 1 and 3",
                new int[]{1, 3, 4, 5}, new int[]{10, 40, 50, 70}, 4, 8, 110),
            new TestCase("Example 3: W=3, duplicate item 1",
                new int[]{2, 1}, new int[]{1, 1}, 2, 3, 3),
            new TestCase("Zero capacity: W=0",
                new int[]{1, 2}, new int[]{10, 20}, 2, 0, 0),
            new TestCase("All weights exceed capacity W=5",
                new int[]{6, 7, 8}, new int[]{10, 20, 30}, 3, 5, 0),
            new TestCase("Single item exact multiple: W=10, wt=[3], val=[6]",
                new int[]{3}, new int[]{6}, 1, 10, 18), // 3 copies = wt 9, val 18
            new TestCase("Single item weight exceeds W: W=2, wt=[3], val=[10]",
                new int[]{3}, new int[]{10}, 1, 2, 0),
            new TestCase("Multiple items with same value density: W=4",
                new int[]{1, 2}, new int[]{2, 4}, 2, 4, 8),
            new TestCase("Greedy counter-example: W=100",
                new int[]{1, 50}, new int[]{1, 30}, 2, 100, 100),
            new TestCase("Capacity 7 with high density combo",
                new int[]{1, 3, 4}, new int[]{10, 15, 40}, 3, 7, 70), // wt=4 (40) + 3*1 (30) = 70
            new TestCase("Prime capacity with different items",
                new int[]{2, 4, 6}, new int[]{5, 11, 15}, 3, 11, 27) // 2 of wt=4 (val=22) + 1 of wt=2 (val=5) = 27
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];
            int res1D = solver.unboundedKnapsack1D(tc.wt, tc.val, tc.n, tc.W);
            int res2D = solver.unboundedKnapsack2D(tc.wt, tc.val, tc.n, tc.W);
            int resMemo = solver.unboundedKnapsackMemo(tc.wt, tc.val, tc.n, tc.W);
            int resRec = solver.unboundedKnapsackRec(tc.wt, tc.val, tc.n, tc.W);

            boolean match1D = (res1D == tc.expected);
            boolean match2D = (res2D == tc.expected);
            boolean matchMemo = (resMemo == tc.expected);
            boolean matchRec = (resRec == tc.expected);

            boolean allPass = match1D && match2D && matchMemo && matchRec;

            System.out.printf("Test %02d: %-52s | Expected: %-4d | Actual: %-4d | %s\n",
                (i + 1),
                tc.description,
                tc.expected,
                res1D,
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    1D DP:    " + res1D + " (" + match1D + ")");
                System.out.println("    2D DP:    " + res2D + " (" + match2D + ")");
                System.out.println("    Memo:     " + resMemo + " (" + matchMemo + ")");
                System.out.println("    Pure Rec: " + resRec + " (" + matchRec + ")");
            } else {
                passedTests++;
            }
        }

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%.1f%%)\n",
            passedTests, totalTests, (passedTests * 100.0) / totalTests);
        System.out.println("----------------------------------------------------------------------------");

        if (passedTests == totalTests) {
            System.out.println(">> ALL TEST CASES PASSED SUCCESSFULLY (100% PASS)!\n");
        } else {
            System.err.println(">> SOME TEST CASES FAILED!");
            System.exit(1);
        }

        // Test reconstruction:
        Map<Integer, Integer> chosen = solver.reconstructItems(new int[]{1, 3, 4, 5}, new int[]{10, 40, 50, 70}, 4, 8);
        System.out.println("Item Reconstruction for Example 2 (W=8): " + chosen);
        System.out.println("  Interpretation: " + chosen);
    }

    private static class TestCase {
        String description;
        int[] wt;
        int[] val;
        int n;
        int W;
        int expected;

        TestCase(String description, int[] wt, int[] val, int n, int W, int expected) {
            this.description = description;
            this.wt = wt;
            this.val = val;
            this.n = n;
            this.W = W;
            this.expected = expected;
        }
    }
}
