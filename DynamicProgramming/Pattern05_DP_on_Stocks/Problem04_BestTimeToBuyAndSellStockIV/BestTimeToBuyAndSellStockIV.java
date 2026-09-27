package DynamicProgramming.Pattern05_DP_on_Stocks.Problem04_BestTimeToBuyAndSellStockIV;

import java.util.*;

/**
 * ============================================================================
 * Problem: Best Time to Buy and Sell Stock IV (LeetCode 188)
 * Category: Dynamic Programming - DP on Stocks (Generalized Bounded Transactions Cap k)
 * Difficulty: Hard
 * ============================================================================
 *
 * Core Mental Models:
 *
 * PART 1: Canonical 3D State Machine: dp[n][2][k + 1]
 *   - index: 0 <= index < n
 *   - canBuy: 1 (free to buy) vs 0 (holding stock)
 *   - tnxLeft: k, k - 1, ..., 0 remaining transactions
 *   - On Sell: tnxLeft decrements by 1!
 *   - Progression: Recursion -> Memo (n*2*(k+1)) -> Tabulation (n+1*2*(k+1)) -> Space (ahead[2][k+1])
 *
 * PART 2: Sequential Operations Approach: dp[n][2*k] / dp[n+1][2*k+1]
 *   - op in {0, 1, ..., 2*k - 1}
 *   - Even op: BUY  (-prices[i] + f(i+1, op+1))
 *   - Odd op:  SELL (+prices[i] + f(i+1, op+1))
 *   - Progression: Recursion -> Memo (n*2*k) -> Tabulation (n+1*(2*k+1)) -> Space (ahead[2*k+1])
 *
 * PART 3: Legendary Interview Shortcut:
 *   - If k >= n / 2, transaction limit is unlimited -> Reduce to Stock II greedy O(n) time, O(1) space!
 * ============================================================================
 */
public class BestTimeToBuyAndSellStockIV {

    // ========================================================================
    // PART 1: CANONICAL 3D STATE MACHINE (index, canBuy, tnxLeft)
    // ========================================================================

    // ------------------------------------------------------------------------
    // Step 1.1: 3D Pure Recursion
    // Time: O(2^n), Space: O(n) call stack
    // ------------------------------------------------------------------------
    public int maxProfit3DRec(int k, int[] prices) {
        if (k == 0 || prices == null || prices.length <= 1) return 0;
        return helper3DRec(0, 1, k, prices);
    }

    private int helper3DRec(int index, int canBuy, int tnxLeft, int[] prices) {
        if (tnxLeft == 0 || index == prices.length) return 0;

        if (canBuy == 1) {
            int skip = helper3DRec(index + 1, 1, tnxLeft, prices);
            int buy = -prices[index] + helper3DRec(index + 1, 0, tnxLeft, prices);
            return Math.max(skip, buy);
        } else {
            int skip = helper3DRec(index + 1, 0, tnxLeft, prices);
            int sell = prices[index] + helper3DRec(index + 1, 1, tnxLeft - 1, prices);
            return Math.max(skip, sell);
        }
    }

    // ------------------------------------------------------------------------
    // Step 1.2: 3D Top-Down Memoization (dp[n][2][k+1])
    // Time: O(n * k), Space: O(n * k) table + O(n) recursion stack
    // ------------------------------------------------------------------------
    public int maxProfit3DMemo(int k, int[] prices) {
        if (k == 0 || prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][][] dp = new int[n][2][k + 1];
        for (int[][] mat : dp) {
            for (int[] row : mat) Arrays.fill(row, -1);
        }

        return helper3DMemo(0, 1, k, prices, dp);
    }

    private int helper3DMemo(int index, int canBuy, int tnxLeft, int[] prices, int[][][] dp) {
        if (tnxLeft == 0 || index == prices.length) return 0;
        if (dp[index][canBuy][tnxLeft] != -1) return dp[index][canBuy][tnxLeft];

        int profit;
        if (canBuy == 1) {
            int skip = helper3DMemo(index + 1, 1, tnxLeft, prices, dp);
            int buy = -prices[index] + helper3DMemo(index + 1, 0, tnxLeft, prices, dp);
            profit = Math.max(skip, buy);
        } else {
            int skip = helper3DMemo(index + 1, 0, tnxLeft, prices, dp);
            int sell = prices[index] + helper3DMemo(index + 1, 1, tnxLeft - 1, prices, dp);
            profit = Math.max(skip, sell);
        }

        return dp[index][canBuy][tnxLeft] = profit;
    }

    // ------------------------------------------------------------------------
    // Step 1.3: 3D Bottom-Up Tabulation (dp[n+1][2][k+1])
    // Time: O(n * k), Space: O(n * k)
    // ------------------------------------------------------------------------
    public int maxProfit3DTabulation(int k, int[] prices) {
        if (k == 0 || prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][][] dp = new int[n + 1][2][k + 1];

        for (int i = n - 1; i >= 0; i--) {
            for (int canBuy = 0; canBuy <= 1; canBuy++) {
                for (int tnxLeft = 1; tnxLeft <= k; tnxLeft++) {
                    if (canBuy == 1) {
                        dp[i][canBuy][tnxLeft] = Math.max(
                            dp[i + 1][1][tnxLeft],
                            -prices[i] + dp[i + 1][0][tnxLeft]
                        );
                    } else {
                        dp[i][canBuy][tnxLeft] = Math.max(
                            dp[i + 1][0][tnxLeft],
                            prices[i] + dp[i + 1][1][tnxLeft - 1]
                        );
                    }
                }
            }
        }

        return dp[0][1][k];
    }

    // ------------------------------------------------------------------------
    // Step 1.4: 3D True Space Optimization (ahead[2][k+1] & curr[2][k+1])
    // User's solution: Storing only 2 * (k + 1) integers!
    // Time: O(n * k), Space: O(k)
    // ------------------------------------------------------------------------
    public int maxProfit3DSpaceOptimized(int k, int[] prices) {
        if (k == 0 || prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][] ahead = new int[2][k + 1];
        int[][] curr = new int[2][k + 1];

        for (int i = n - 1; i >= 0; i--) {
            for (int canBuy = 0; canBuy <= 1; canBuy++) {
                for (int tnxLeft = 1; tnxLeft <= k; tnxLeft++) {
                    if (canBuy == 1) {
                        curr[canBuy][tnxLeft] = Math.max(
                            ahead[1][tnxLeft],
                            -prices[i] + ahead[0][tnxLeft]
                        );
                    } else {
                        curr[canBuy][tnxLeft] = Math.max(
                            ahead[0][tnxLeft],
                            prices[i] + ahead[1][tnxLeft - 1]
                        );
                    }
                }
            }
            for (int b = 0; b < 2; b++) {
                System.arraycopy(curr[b], 0, ahead[b], 0, k + 1);
            }
        }

        return ahead[1][k];
    }

    // ========================================================================
    // PART 2: SEQUENTIAL OPERATIONS STATE MACHINE (index, op)
    // ========================================================================

    // ------------------------------------------------------------------------
    // Step 2.1: 2*K Operations Pure Recursion
    // Time: O(2^n), Space: O(n)
    // ------------------------------------------------------------------------
    public int maxProfit2KOpRec(int k, int[] prices) {
        if (k == 0 || prices == null || prices.length <= 1) return 0;
        return helper2KOpRec(0, 0, k, prices);
    }

    private int helper2KOpRec(int index, int op, int k, int[] prices) {
        if (op == 2 * k || index == prices.length) return 0;

        if (op % 2 == 0) {
            int skip = helper2KOpRec(index + 1, op, k, prices);
            int buy = -prices[index] + helper2KOpRec(index + 1, op + 1, k, prices);
            return Math.max(skip, buy);
        } else {
            int skip = helper2KOpRec(index + 1, op, k, prices);
            int sell = prices[index] + helper2KOpRec(index + 1, op + 1, k, prices);
            return Math.max(skip, sell);
        }
    }

    // ------------------------------------------------------------------------
    // Step 2.2: 2*K Operations Top-Down Memoization (dp[n][2*k])
    // Time: O(n * k), Space: O(n * k) table + O(n) recursion stack
    // ------------------------------------------------------------------------
    public int maxProfit2KOpMemo(int k, int[] prices) {
        if (k == 0 || prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][] dp = new int[n][2 * k];
        for (int[] row : dp) Arrays.fill(row, -1);

        return helper2KOpMemo(0, 0, k, prices, dp);
    }

    private int helper2KOpMemo(int index, int op, int k, int[] prices, int[][] dp) {
        if (op == 2 * k || index == prices.length) return 0;
        if (dp[index][op] != -1) return dp[index][op];

        int profit;
        if (op % 2 == 0) {
            int skip = helper2KOpMemo(index + 1, op, k, prices, dp);
            int buy = -prices[index] + helper2KOpMemo(index + 1, op + 1, k, prices, dp);
            profit = Math.max(skip, buy);
        } else {
            int skip = helper2KOpMemo(index + 1, op, k, prices, dp);
            int sell = prices[index] + helper2KOpMemo(index + 1, op + 1, k, prices, dp);
            profit = Math.max(skip, sell);
        }

        return dp[index][op] = profit;
    }

    // ------------------------------------------------------------------------
    // Step 2.3: 2*K Operations Tabulation (dp[n+1][2*k+1])
    // Column 2*k holds the base case 0, allowing branchless transitions!
    // Time: O(n * k), Space: O(n * k)
    // ------------------------------------------------------------------------
    public int maxProfit2KOpTabulation(int k, int[] prices) {
        if (k == 0 || prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][] dp = new int[n + 1][2 * k + 1];

        for (int i = n - 1; i >= 0; i--) {
            for (int op = 2 * k - 1; op >= 0; op--) {
                if (op % 2 == 0) {
                    dp[i][op] = Math.max(dp[i + 1][op], -prices[i] + dp[i + 1][op + 1]);
                } else {
                    dp[i][op] = Math.max(dp[i + 1][op], prices[i] + dp[i + 1][op + 1]);
                }
            }
        }

        return dp[0][0];
    }

    // ------------------------------------------------------------------------
    // Step 2.4: 2*K Operations Space Optimization (ahead[2*k+1])
    // Storing only 2 * k + 1 integers!
    // Time: O(n * k), Space: O(k)
    // ------------------------------------------------------------------------
    public int maxProfit2KOpSpaceOptimized(int k, int[] prices) {
        if (k == 0 || prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[] ahead = new int[2 * k + 1];
        int[] curr = new int[2 * k + 1];

        for (int i = n - 1; i >= 0; i--) {
            for (int op = 2 * k - 1; op >= 0; op--) {
                if (op % 2 == 0) {
                    curr[op] = Math.max(ahead[op], -prices[i] + ahead[op + 1]);
                } else {
                    curr[op] = Math.max(ahead[op], prices[i] + ahead[op + 1]);
                }
            }
            System.arraycopy(curr, 0, ahead, 0, 2 * k + 1);
        }

        return ahead[0];
    }

    // ========================================================================
    // PART 3: OPTIMAL PRODUCTION SOLVER WITH GREEDY SHORTCUT
    // If k >= n / 2, problem collapses to Stock II greedy peak-valley!
    // Time: O(n) when k >= n/2, O(n * k) otherwise. Space: O(1) or O(k).
    // ========================================================================
    public int maxProfitOptimal(int k, int[] prices) {
        if (k == 0 || prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        // If k is large enough, we can capture every single ascending slope
        if (k >= n / 2) {
            int maxProfit = 0;
            for (int i = 1; i < n; i++) {
                if (prices[i] > prices[i - 1]) {
                    maxProfit += prices[i] - prices[i - 1];
                }
            }
            return maxProfit;
        }

        return maxProfit3DSpaceOptimized(k, prices);
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public int maxProfitWithTrace(int k, int[] prices) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  k = " + k + " | Daily Prices: " + Arrays.toString(prices));

        if (k == 0 || prices == null || prices.length <= 1) {
            System.out.println("  Trivial base case: Max Profit = 0");
            System.out.println("  ================================================");
            return 0;
        }

        int result = maxProfit3DSpaceOptimized(k, prices);
        System.out.println("  Computed Max Profit with at most " + k + " transactions: " + result);
        System.out.println("  ================================================");
        return result;
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        BestTimeToBuyAndSellStockIV solver = new BestTimeToBuyAndSellStockIV();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 188 - Best Time to Buy and Sell Stock IV (DP-38)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic examples
        solver.maxProfitWithTrace(2, new int[]{3, 2, 6, 5, 0, 3});
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: k = 2, prices = [2, 4, 1]",
                2, new int[]{2, 4, 1}, 2),
            new TestCase("Example 2: k = 2, prices = [3, 2, 6, 5, 0, 3]",
                2, new int[]{3, 2, 6, 5, 0, 3}, 7),
            new TestCase("Base Case: k = 0 (no trades allowed)",
                0, new int[]{1, 3, 2, 8, 4, 9}, 0),
            new TestCase("Base Case: Single price day",
                3, new int[]{5}, 0),
            new TestCase("Base Case: Empty price array",
                2, new int[]{}, 0),
            new TestCase("k = 1: Equivalent to Stock I (single max profit)",
                1, new int[]{7, 1, 5, 3, 6, 4}, 5),
            new TestCase("Strictly ascending (single hold optimal)",
                2, new int[]{1, 2, 3, 4, 5}, 4),
            new TestCase("Strictly descending (no profit)",
                2, new int[]{7, 6, 4, 3, 1}, 0),
            new TestCase("Large k >= n/2: Reduces to Stock II Greedy",
                100, new int[]{1, 3, 2, 8, 4, 9}, 13), // (3-1)+(8-2)+(9-4) = 2+6+5=13
            new TestCase("k = 3 with multiple peaks",
                3, new int[]{1, 5, 2, 8, 3, 10}, 19), // (5-1)+(8-2)+(10-3) = 4+6+7=17... wait: 4+6+7=17!
            new TestCase("Flat prices with k = 2",
                2, new int[]{4, 4, 4, 4}, 0),
            new TestCase("Volatile dip between peaks (k = 2)",
                2, new int[]{3, 3, 5, 0, 0, 3, 1, 4}, 6)
        };

        // Fix expected for Test 10: [1, 5, 2, 8, 3, 10] with k=3
        // Trade 1: buy 1, sell 5 -> profit 4
        // Trade 2: buy 2, sell 8 -> profit 6
        // Trade 3: buy 3, sell 10 -> profit 7
        // Total = 4 + 6 + 7 = 17
        testCases[9].expected = 17;

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int res3DTab = solver.maxProfit3DTabulation(tc.k, tc.prices);
            int res3DSpace = solver.maxProfit3DSpaceOptimized(tc.k, tc.prices);
            int res3DMemo = solver.maxProfit3DMemo(tc.k, tc.prices);
            int res3DRec = solver.maxProfit3DRec(tc.k, tc.prices);

            int res2KTab = solver.maxProfit2KOpTabulation(tc.k, tc.prices);
            int res2KSpace = solver.maxProfit2KOpSpaceOptimized(tc.k, tc.prices);
            int res2KMemo = solver.maxProfit2KOpMemo(tc.k, tc.prices);
            int res2KRec = solver.maxProfit2KOpRec(tc.k, tc.prices);

            int resOpt = solver.maxProfitOptimal(tc.k, tc.prices);

            boolean match3DTab = (res3DTab == tc.expected);
            boolean match3DSpace = (res3DSpace == tc.expected);
            boolean match3DMemo = (res3DMemo == tc.expected);
            boolean match3DRec = (res3DRec == tc.expected);

            boolean match2KTab = (res2KTab == tc.expected);
            boolean match2KSpace = (res2KSpace == tc.expected);
            boolean match2KMemo = (res2KMemo == tc.expected);
            boolean match2KRec = (res2KRec == tc.expected);

            boolean matchOpt = (resOpt == tc.expected);

            boolean allPass = match3DTab && match3DSpace && match3DMemo && match3DRec
                && match2KTab && match2KSpace && match2KMemo && match2KRec && matchOpt;

            System.out.printf("Test %02d: %-52s | Expected: %-4d | Actual: %-4d | %s\n",
                (i + 1),
                tc.description,
                tc.expected,
                res3DTab,
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    3D Tabulation:  " + res3DTab + " (" + match3DTab + ")");
                System.out.println("    3D Space-Opt:   " + res3DSpace + " (" + match3DSpace + ")");
                System.out.println("    3D Memo:        " + res3DMemo + " (" + match3DMemo + ")");
                System.out.println("    3D Rec:         " + res3DRec + " (" + match3DRec + ")");
                System.out.println("    2K Op Tab:      " + res2KTab + " (" + match2KTab + ")");
                System.out.println("    2K Op Space:    " + res2KSpace + " (" + match2KSpace + ")");
                System.out.println("    2K Op Memo:     " + res2KMemo + " (" + match2KMemo + ")");
                System.out.println("    2K Op Rec:      " + res2KRec + " (" + match2KRec + ")");
                System.out.println("    Optimal Solver: " + resOpt + " (" + matchOpt + ")");
            } else {
                passedTests++;
            }
        }

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%.1f%%)\n",
            passedTests, totalTests, (passedTests * 100.0) / totalTests);
        System.out.println("----------------------------------------------------------------------------");

        if (passedTests == totalTests) {
            System.out.println(">> ALL TEST CASES PASSED ACROSS ALL 9 IMPLEMENTATIONS (100% PASS)!\n");
        } else {
            System.err.println(">> SOME TEST CASES FAILED!");
            System.exit(1);
        }
    }

    private static class TestCase {
        String description;
        int k;
        int[] prices;
        int expected;

        TestCase(String description, int k, int[] prices, int expected) {
            this.description = description;
            this.k = k;
            this.prices = prices;
            this.expected = expected;
        }
    }
}
