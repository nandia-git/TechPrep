package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem11_RodCutting;

import java.util.*;

/**
 * ============================================================================
 * Problem: Rod Cutting Problem (Classical DP-24)
 * Category: Dynamic Programming - Knapsack / Subsets (Unbounded Knapsack)
 * Difficulty: Medium
 * ============================================================================
 *
 * Problem Statement:
 * Given a rod of length n inches and an array of prices, price[], where price[i]
 * denotes the price of a rod piece of length i + 1. Determine the maximum value
 * obtainable by cutting up the rod and selling the pieces.
 *
 * Isomorphism to Unbounded Knapsack:
 * - Rod length n          <===> Knapsack capacity W
 * - Cut length (i + 1)    <===> Item weight wt[i]
 * - Piece price price[i]  <===> Item value val[i]
 * - Unlimited piece cuts  <===> Infinite item supply
 *
 * Invariant:
 * - State: f(i, target) = max profit with rod pieces up to length (i + 1).
 * - 1D Array Traversal: Iterate left-to-right (rodLen up to n) to allow
 *   unbounded multiple cuts of the same piece length.
 * ============================================================================
 */
public class RodCutting {

    // ========================================================================
    // Implementation 1: User's Pure Recursion
    // Time: O(2^n), Space: O(n) call stack
    // ========================================================================
    public int rodCuttingRec(int[] price, int n) {
        return maxValueRec(price.length - 1, n, price);
    }

    private int maxValueRec(int index, int target, int[] price) {
        if (target == 0) return 0;
        if (index == 0) {
            return (target / (index + 1)) * price[index];
        }

        int notPick = maxValueRec(index - 1, target, price);
        int pick = 0;
        int rodLen = index + 1;
        if (rodLen <= target) {
            pick = price[index] + maxValueRec(index, target - rodLen, price);
        }

        return Math.max(notPick, pick);
    }

    // ========================================================================
    // Implementation 2: User's Top-Down 2D Memoization
    // Time: O(n^2), Space: O(n^2) matrix + O(n) recursion stack
    // ========================================================================
    public int rodCuttingMemo(int[] price, int n) {
        int[][] dp = new int[price.length][n + 1];
        for (int[] row : dp) Arrays.fill(row, -1);
        return maxValueMemo(price.length - 1, n, price, dp);
    }

    private int maxValueMemo(int index, int target, int[] price, int[][] dp) {
        if (target == 0) return 0;
        if (index == 0) {
            return (target / (index + 1)) * price[index];
        }

        if (dp[index][target] != -1) return dp[index][target];

        int notPick = maxValueMemo(index - 1, target, price, dp);
        int pick = 0;
        int rodLen = index + 1;
        if (rodLen <= target) {
            pick = price[index] + maxValueMemo(index, target - rodLen, price, dp);
        }

        return dp[index][target] = Math.max(notPick, pick);
    }

    // ========================================================================
    // Implementation 3: User's 2D Bottom-Up Tabulation
    // Time: O(n^2), Space: O(n^2)
    // ========================================================================
    public int rodCutting2D(int[] price, int n) {
        int[][] dp = new int[price.length][n + 1];

        // Base row: using only piece length 1 (index 0)
        for (int i = 0; i <= n; i++) {
            dp[0][i] = (i / 1) * price[0];
        }

        for (int i = 1; i < price.length; i++) {
            int rodLen = i + 1;
            for (int j = 0; j <= n; j++) {
                int notPick = dp[i - 1][j];
                int pick = (rodLen <= j) ? price[i] + dp[i][j - rodLen] : 0; // Same row i!
                dp[i][j] = Math.max(notPick, pick);
            }
        }

        return dp[price.length - 1][n];
    }

    // ========================================================================
    // Implementation 4: Clean Canonical 1D Space-Optimized DP (Staff Pick)
    // Forward loop enables unbounded reuse of piece lengths
    // Time: O(n^2), Space: O(n)
    // ========================================================================
    public int rodCutting1D(int[] price, int n) {
        int[] dp = new int[n + 1];

        for (int i = 0; i < price.length; i++) {
            int rodLen = i + 1;
            for (int j = rodLen; j <= n; j++) {
                dp[j] = Math.max(dp[j], price[i] + dp[j - rodLen]);
            }
        }

        return dp[n];
    }

    // ========================================================================
    // Implementation 5: Reconstructing Optimal Cut Lengths (Follow-Up)
    // Time: O(n^2), Space: O(n)
    // ========================================================================
    public List<Integer> reconstructCuts(int[] price, int n) {
        int[] dp = new int[n + 1];
        int[] bestCut = new int[n + 1];

        for (int i = 0; i < price.length; i++) {
            int rodLen = i + 1;
            for (int j = rodLen; j <= n; j++) {
                if (price[i] + dp[j - rodLen] > dp[j]) {
                    dp[j] = price[i] + dp[j - rodLen];
                    bestCut[j] = rodLen;
                }
            }
        }

        List<Integer> cuts = new ArrayList<>();
        int curr = n;
        while (curr > 0 && bestCut[curr] > 0) {
            cuts.add(bestCut[curr]);
            curr -= bestCut[curr];
        }
        return cuts;
    }

    // ========================================================================
    // Visual Trace Helper: Step-by-Step State Transition Tracer
    // ========================================================================
    public int rodCuttingWithTrace(int[] price, int n) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Rod Length n: " + n);
        for (int i = 0; i < price.length; i++) {
            System.out.println("  Length " + (i + 1) + " -> Price: " + price[i]);
        }

        int[] dp = new int[n + 1];
        System.out.println("  Initial DP Table: " + Arrays.toString(dp));

        for (int i = 0; i < price.length; i++) {
            int rodLen = i + 1;
            System.out.println("  Processing Cut Length " + rodLen + " (Price: " + price[i] + "):");
            for (int j = rodLen; j <= n; j++) {
                int oldVal = dp[j];
                int candidate = price[i] + dp[j - rodLen];
                if (candidate > dp[j]) {
                    dp[j] = candidate;
                    System.out.println("    dp[" + j + "] updated: " + oldVal + " -> max(" + oldVal + ", " + price[i] + " + dp[" + (j - rodLen) + "](" + dp[j - rodLen] + ")) = " + dp[j]);
                }
            }
            System.out.println("    DP State after Length " + rodLen + ": " + Arrays.toString(dp));
        }

        System.out.println("  Final Maximum Profit: " + dp[n]);
        System.out.println("  ================================================");
        return dp[n];
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        RodCutting solver = new RodCutting();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: Rod Cutting Problem (Classical DP-24)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.rodCuttingWithTrace(new int[]{1, 5, 8, 9, 10, 17, 17, 20}, 8);
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: n=8, cuts of length 2 and 6 (5+17=22)",
                new int[]{1, 5, 8, 9, 10, 17, 17, 20}, 8, 22),
            new TestCase("Example 2: n=8, 8 cuts of length 1 (8*3=24)",
                new int[]{3, 5, 8, 9, 10, 17, 17, 20}, 8, 24),
            new TestCase("Example 3: n=4, two cuts of length 2 (5+5=10)",
                new int[]{2, 5, 7, 8}, 4, 10),
            new TestCase("Single element rod: n=1, price=[5]",
                new int[]{5}, 1, 5),
            new TestCase("Uncut rod is strictly optimal: n=4, price=[1, 2, 3, 100]",
                new int[]{1, 2, 3, 100}, 4, 100),
            new TestCase("Multiple cuts of length 1: n=4, price=[10, 1, 1, 1]",
                new int[]{10, 1, 1, 1}, 4, 40),
            new TestCase("Split into odd + even piece: n=5, price=[1, 5, 8, 9, 10]",
                new int[]{1, 5, 8, 9, 10}, 5, 13), // len 2 (5) + len 3 (8) = 13
            new TestCase("All unit value rates: n=4, price=[2, 4, 6, 8]",
                new int[]{2, 4, 6, 8}, 4, 8),
            new TestCase("Irregular prices: n=5, price=[2, 6, 7, 10, 13]",
                new int[]{2, 6, 7, 10, 13}, 5, 14), // len 2 (6) + len 2 (6) + len 1 (2) = 14
            new TestCase("Linear unit pricing: n=10",
                new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 10, 10)
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];
            int res1D = solver.rodCutting1D(tc.price, tc.n);
            int res2D = solver.rodCutting2D(tc.price, tc.n);
            int resMemo = solver.rodCuttingMemo(tc.price, tc.n);
            int resRec = solver.rodCuttingRec(tc.price, tc.n);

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

        // Test Cut Reconstruction:
        List<Integer> cuts = solver.reconstructCuts(new int[]{1, 5, 8, 9, 10, 17, 17, 20}, 8);
        System.out.println("Optimal Cut Lengths for Example 1 (n=8): " + cuts);
    }

    private static class TestCase {
        String description;
        int[] price;
        int n;
        int expected;

        TestCase(String description, int[] price, int n, int expected) {
            this.description = description;
            this.price = price;
            this.n = n;
            this.expected = expected;
        }
    }
}
