package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem06_Knapsack01;

import java.util.*;

/**
 * ============================================================================
 * Problem: 0/1 Knapsack Problem
 * Category: Dynamic Programming - Knapsack / Subsets (DP-19)
 * Difficulty: Medium
 * ============================================================================
 *
 * Problem Statement:
 * You are given weights and values of 'n' items, and a knapsack with maximum
 * weight capacity 'W'.
 * Select a subset of items to put into the knapsack such that:
 * 1. The total weight does not exceed 'W'.
 * 2. The total value is maximized.
 * 3. Each item can either be chosen ONCE (1) or NOT chosen (0).
 *
 * Return the maximum value achievable.
 *
 * Constraints:
 * - 1 <= n <= 1000
 * - 1 <= W <= 1000
 * - 1 <= wt[i] <= 1000
 * - 1 <= val[i] <= 1000
 *
 * Key Invariants:
 * 1. dp[i][w] represents the maximum value using a subset of items [0..i] with
 *    capacity AT MOST w (not necessarily exact weight w!).
 * 2. 0/1 Bounded Selection:
 *    Because each item can only be taken once, the 1D space optimization MUST
 *    iterate right-to-left (w = W down to wt[i]).
 *    Iterating left-to-right would allow multiple uses of the same item
 *    (which solves Unbounded Knapsack / DP-23 instead).
 * ============================================================================
 */
public class Knapsack01 {

    // ========================================================================
    // Implementation 1: User's 1D Space-Optimized Implementation
    // Time: O(n * W), Space: O(W)
    // ========================================================================
    public int knapsackUser(int W, int[] val, int[] wt) {
        int n = wt.length;
        int[] dp = new int[W + 1];

        // Fill base row for item 0
        // Corrected invariant: for ALL capacities w >= wt[0], item 0 can be taken!
        for (int w = wt[0]; w <= W; w++) {
            dp[w] = val[0];
        }

        for (int i = 1; i < n; i++) {
            for (int j = W; j >= 1; j--) {
                int notPick = dp[j];
                int pick = (wt[i] <= j) ? dp[j - wt[i]] + val[i] : Integer.MIN_VALUE;
                dp[j] = Math.max(pick, notPick);
            }
        }

        return dp[W];
    }

    // ========================================================================
    // Implementation 2: Pure Recursion
    // Time: O(2^n), Space: O(n) call stack
    // ========================================================================
    public int knapsackRec(int W, int[] val, int[] wt) {
        return recHelper(wt.length - 1, W, val, wt);
    }

    private int recHelper(int index, int W, int[] val, int[] wt) {
        if (W == 0) return 0;
        if (index == 0) {
            return (wt[0] <= W) ? val[0] : 0;
        }

        int notPick = recHelper(index - 1, W, val, wt);
        int pick = 0;
        if (wt[index] <= W) {
            pick = val[index] + recHelper(index - 1, W - wt[index], val, wt);
        }

        return Math.max(pick, notPick);
    }

    // ========================================================================
    // Implementation 3: Top-Down Memoization
    // Time: O(n * W), Space: O(n * W) table + O(n) call stack
    // ========================================================================
    public int knapsackMemo(int W, int[] val, int[] wt) {
        int n = wt.length;
        int[][] dp = new int[n][W + 1];
        for (int[] row : dp) Arrays.fill(row, -1);
        return memoHelper(n - 1, W, val, wt, dp);
    }

    private int memoHelper(int index, int W, int[] val, int[] wt, int[][] dp) {
        if (W == 0) return 0;
        if (index == 0) {
            return (wt[0] <= W) ? val[0] : 0;
        }

        if (dp[index][W] != -1) return dp[index][W];

        int notPick = memoHelper(index - 1, W, val, wt, dp);
        int pick = 0;
        if (wt[index] <= W) {
            pick = val[index] + memoHelper(index - 1, W - wt[index], val, wt, dp);
        }

        return dp[index][W] = Math.max(pick, notPick);
    }

    // ========================================================================
    // Implementation 4: Bottom-Up 2D Tabulation
    // Time: O(n * W), Space: O(n * W)
    // ========================================================================
    public int knapsackTab(int W, int[] val, int[] wt) {
        int n = wt.length;
        int[][] dp = new int[n][W + 1];

        // Base case: for item 0, any capacity w >= wt[0] can fit item 0
        for (int w = wt[0]; w <= W; w++) {
            dp[0][w] = val[0];
        }

        for (int i = 1; i < n; i++) {
            for (int w = 1; w <= W; w++) {
                int notPick = dp[i - 1][w];
                int pick = (wt[i] <= w) ? dp[i - 1][w - wt[i]] + val[i] : 0;
                dp[i][w] = Math.max(pick, notPick);
            }
        }

        return dp[n - 1][W];
    }

    // ========================================================================
    // Implementation 5: Space-Optimized 2 Rows (prev & curr)
    // Time: O(n * W), Space: O(W)
    // ========================================================================
    public int knapsackTwoRows(int W, int[] val, int[] wt) {
        int n = wt.length;
        int[] prev = new int[W + 1];

        for (int w = wt[0]; w <= W; w++) {
            prev[w] = val[0];
        }

        for (int i = 1; i < n; i++) {
            int[] curr = new int[W + 1];
            for (int w = 1; w <= W; w++) {
                int notPick = prev[w];
                int pick = (wt[i] <= w) ? prev[w - wt[i]] + val[i] : 0;
                curr[w] = Math.max(pick, notPick);
            }
            prev = curr;
        }

        return prev[W];
    }

    // ========================================================================
    // Implementation 6: Single 1D Array Backwards Traversal (Staff / Senior Flex)
    // Time: O(n * W), Space: O(W) - exactly 1 array!
    // ========================================================================
    public int knapsack1D(int W, int[] val, int[] wt) {
        int n = wt.length;
        int[] dp = new int[W + 1];

        for (int i = 0; i < n; i++) {
            for (int w = W; w >= wt[i]; w--) {
                dp[w] = Math.max(dp[w], dp[w - wt[i]] + val[i]);
            }
        }

        return dp[W];
    }

    // ========================================================================
    // Visual Trace Demonstration Helper
    // ========================================================================
    public static void knapsackWithTrace(int W, int[] val, int[] wt) {
        System.out.println("\n  === TRACE: 0/1 Knapsack Execution ===");
        System.out.println("  Capacity W: " + W);
        System.out.println("  Weights:    " + Arrays.toString(wt));
        System.out.println("  Values:     " + Arrays.toString(val));

        int[] dp = new int[W + 1];
        System.out.printf("  Initial dp: %s\n", Arrays.toString(dp));

        for (int i = 0; i < wt.length; i++) {
            for (int w = W; w >= wt[i]; w--) {
                dp[w] = Math.max(dp[w], dp[w - wt[i]] + val[i]);
            }
            System.out.printf("  After item %d (wt=%d, val=%d): %s\n", i, wt[i], val[i], Arrays.toString(dp));
        }

        System.out.println("  --> Maximum Achievable Value: " + dp[W]);
    }

    // ========================================================================
    // Comprehensive Test Runner (14 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        Knapsack01 solver = new Knapsack01();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 06: 0/1 Knapsack Problem (DP-19)");
        System.out.println(" Multi-Tier Verification & Capacity Invariant Audit");
        System.out.println("============================================================================");

        int[] capacities = {
            4,    // 1
            5,    // 2
            50,   // 3
            10,   // 4
            3,    // 5
            0,    // 6
            10,   // 7
            7,    // 8
            6,    // 9
            8,    // 10
            15,   // 11
            100,  // 12
            5,    // 13
            10    // 14
        };

        int[][] weights = {
            // 1. Standard GfG example: wt = [4, 5, 1], val = [1, 2, 3], W = 4 -> 3
            {4, 5, 1},
            // 2. Standard 3 items: wt = [2, 3, 5], val = [30, 40, 60], W = 5 -> 70 ([2, 3])
            {2, 3, 5},
            // 3. Classic 3 items: wt = [10, 20, 30], val = [60, 100, 120], W = 50 -> 220 ([20, 30])
            {10, 20, 30},
            // 4. Single item fits: wt = [5], val = [10], W = 10 -> 10
            {5},
            // 5. Single item does not fit: wt = [5], val = [10], W = 3 -> 0
            {5},
            // 6. Zero capacity: wt = [1, 2], val = [10, 20], W = 0 -> 0
            {1, 2},
            // 7. All items fit: wt = [1, 2, 3], val = [10, 20, 30], W = 10 -> 60
            {1, 2, 3},
            // 8. Greedy heuristic fails: wt = [1, 3, 4, 5], val = [1, 4, 5, 7], W = 7 -> 9 ([3, 4])
            {1, 3, 4, 5},
            // 9. Multi-item equal weight: wt = [2, 2, 2], val = [10, 20, 30], W = 6 -> 60
            {2, 2, 2},
            // 10. Heavy item with high value vs multiple smaller: wt = [2, 3, 4, 5], val = [3, 4, 5, 6], W = 8 -> 10 ([3, 5] or [4, 4])
            {2, 3, 4, 5},
            // 11. 5 items mixed: wt = [1, 5, 3, 4, 7], val = [2, 7, 4, 5, 9], W = 15 -> 23
            {1, 5, 3, 4, 7},
            // 12. Large scale weights: wt = [10, 20, 30, 40], val = [100, 200, 300, 400], W = 100 -> 1000
            {10, 20, 30, 40},
            // 13. High value item out of reach: wt = [6, 2, 3], val = [100, 20, 30], W = 5 -> 50
            {6, 2, 3},
            // 14. Multiple items with same value: wt = [3, 4, 5], val = [30, 30, 30], W = 10 -> 60
            {3, 4, 5}
        };

        int[][] values = {
            {1, 2, 3},
            {30, 40, 60},
            {60, 100, 120},
            {10},
            {10},
            {10, 20},
            {10, 20, 30},
            {1, 4, 5, 7},
            {10, 20, 30},
            {3, 4, 5, 6},
            {2, 7, 4, 5, 9},
            {100, 200, 300, 400},
            {100, 20, 30},
            {30, 30, 30}
        };

        int[] expected = {
            3,     // 1
            70,    // 2
            220,   // 3
            10,    // 4
            0,     // 5
            0,     // 6
            60,    // 7
            9,     // 8
            60,    // 9
            10,    // 10
            20,    // 11
            1000,  // 12
            50,    // 13
            60     // 14
        };

        String[] descriptions = {
            "GfG Example 1: wt=[4,5,1], val=[1,2,3], W=4",
            "3 items: wt=[2,3,5], val=[30,40,60], W=5",
            "Classic: wt=[10,20,30], val=[60,100,120], W=50",
            "Single item fits: wt=[5], val=[10], W=10",
            "Single item doesn't fit: wt=[5], val=[10], W=3",
            "Zero capacity W=0",
            "All items fit: wt=[1,2,3], val=[10,20,30], W=10",
            "Greedy fails: wt=[1,3,4,5], val=[1,4,5,7], W=7",
            "Equal weights wt=[2,2,2], val=[10,20,30], W=6",
            "Combinations: wt=[2,3,4,5], val=[3,4,5,6], W=8",
            "5 items mixed: W=15",
            "Large scale weights: W=100",
            "High value item out of reach: W=5",
            "Identical values wt=[3,4,5], val=[30,30,30], W=10"
        };

        for (int t = 0; t < capacities.length; t++) {
            total++;
            int W = capacities[t];
            int[] wt = weights[t];
            int[] val = values[t];
            int exp = expected[t];

            int resUser = solver.knapsackUser(W, val, wt);
            int resRec  = solver.knapsackRec(W, val, wt);
            int resMemo = solver.knapsackMemo(W, val, wt);
            int resTab  = solver.knapsackTab(W, val, wt);
            int resTwo  = solver.knapsackTwoRows(W, val, wt);
            int res1D   = solver.knapsack1D(W, val, wt);

            boolean allMatch = (resUser == exp) && (resRec == exp) && (resMemo == exp)
                    && (resTab == exp) && (resTwo == exp) && (res1D == exp);

            if (allMatch) {
                passed++;
                System.out.printf("Test %2d: %-48s | Expected: %4d -> [PASS]\n",
                        (t + 1), descriptions[t], exp);
                System.out.printf("         User: %4d | Rec: %4d | Memo: %4d | Tab: %4d | TwoRow: %4d | 1D: %4d\n",
                        resUser, resRec, resMemo, resTab, resTwo, res1D);
            } else {
                System.out.printf("Test %2d: %-48s | Expected: %4d -> [FAIL]\n",
                        (t + 1), descriptions[t], exp);
                System.out.printf("         User: %4d | Rec: %4d | Memo: %4d | Tab: %4d | TwoRow: %4d | 1D: %4d\n",
                        resUser, resRec, resMemo, resTab, resTwo, res1D);
            }
        }

        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (Test Case 2: wt=[2, 3, 5], val=[30, 40, 60], W=5)");
        System.out.println("============================================================================");
        knapsackWithTrace(capacities[1], values[1], weights[1]);

        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)\n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
