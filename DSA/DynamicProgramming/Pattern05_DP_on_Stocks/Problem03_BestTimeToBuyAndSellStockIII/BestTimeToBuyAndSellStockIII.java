package DynamicProgramming.Pattern05_DP_on_Stocks.Problem03_BestTimeToBuyAndSellStockIII;

import java.util.*;

/**
 * ============================================================================
 * Problem: Best Time to Buy and Sell Stock III (LeetCode 123)
 * Category: Dynamic Programming - DP on Stocks (Multi-Dimensional State Machine)
 * Difficulty: Hard
 * ============================================================================
 *
 * Core Mental Models:
 *
 * PART 1: Canonical 3D State Machine: dp[n][2][3]
 *   - index: 0 <= index < n
 *   - canBuy: 1 (free to buy) vs 0 (holding stock)
 *   - tnxLeft: 2, 1, 0 remaining transactions
 *   - On Sell: tnxLeft decrements by 1!
 *   - Progression: Recursion -> Memo (n*2*3) -> Tabulation (n+1*2*3) -> Space (ahead[2][3])
 *
 * PART 2: Sequential Operations Approach: dp[n][4] / dp[n+1][5]
 *   - op in {0, 1, 2, 3} (Buy 1, Sell 1, Buy 2, Sell 2)
 *   - Even op: BUY  (-prices[i] + f(i+1, op+1))
 *   - Odd op:  SELL (+prices[i] + f(i+1, op+1))
 *   - Progression: Recursion -> Memo (n*4) -> Tabulation (n+1*5) -> Space (ahead[5])
 *
 * PART 3: Forward 4 Variables (Micro-Optimization):
 *   - buy1, sell1, buy2, sell2
 * ============================================================================
 */
public class BestTimeToBuyAndSellStockIII {

    // ========================================================================
    // PART 1: CANONICAL 3D STATE MACHINE (index, canBuy, tnxLeft)
    // ========================================================================

    // ------------------------------------------------------------------------
    // Step 1.1: 3D Pure Recursion
    // Time: O(2^n), Space: O(n) call stack
    // ------------------------------------------------------------------------
    public int maxProfit3DRec(int[] prices) {
        return helper3DRec(0, 1, 2, prices);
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
    // Step 1.2: 3D Top-Down Memoization (dp[n][2][3])
    // Time: O(n * 2 * 3) = O(n), Space: O(n * 6) table + O(n) recursion stack
    // ------------------------------------------------------------------------
    public int maxProfit3DMemo(int[] prices) {
        int n = prices.length;
        if (n <= 1) return 0;

        int[][][] dp = new int[n][2][3];
        for (int[][] mat : dp) {
            for (int[] row : mat) Arrays.fill(row, -1);
        }

        return helper3DMemo(0, 1, 2, prices, dp);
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
    // Step 1.3: 3D Bottom-Up Tabulation (dp[n+1][2][3])
    // Time: O(n * 2 * 3) = O(n), Space: O(n * 6)
    // ------------------------------------------------------------------------
    public int maxProfit3DTabulation(int[] prices) {
        int n = prices.length;
        if (n <= 1) return 0;

        int[][][] dp = new int[n + 1][2][3];

        for (int i = n - 1; i >= 0; i--) {
            for (int canBuy = 0; canBuy <= 1; canBuy++) {
                for (int tnxLeft = 1; tnxLeft <= 2; tnxLeft++) {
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

        return dp[0][1][2];
    }

    // ------------------------------------------------------------------------
    // Step 1.4: 3D True Space Optimization (ahead[2][3] & curr[2][3])
    // Only 6 integers stored at any time!
    // Time: O(n), Space: O(1)
    // ------------------------------------------------------------------------
    public int maxProfit3DSpaceOptimized(int[] prices) {
        int n = prices.length;
        if (n <= 1) return 0;

        int[][] ahead = new int[2][3];
        int[][] curr = new int[2][3];

        for (int i = n - 1; i >= 0; i--) {
            for (int canBuy = 0; canBuy <= 1; canBuy++) {
                for (int tnxLeft = 1; tnxLeft <= 2; tnxLeft++) {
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
                System.arraycopy(curr[b], 0, ahead[b], 0, 3);
            }
        }

        return ahead[1][2];
    }

    // ========================================================================
    // PART 2: SEQUENTIAL OPERATIONS STATE MACHINE (index, op)
    // ========================================================================

    // ------------------------------------------------------------------------
    // Step 2.1: 4-Op Pure Recursion
    // op: 0=Buy1, 1=Sell1, 2=Buy2, 3=Sell2, 4=Done
    // Time: O(2^n), Space: O(n)
    // ------------------------------------------------------------------------
    public int maxProfit4OpRec(int[] prices) {
        return helper4OpRec(0, 0, prices);
    }

    private int helper4OpRec(int index, int op, int[] prices) {
        if (op == 4 || index == prices.length) return 0;

        if (op % 2 == 0) {
            // Even: BUY
            int skip = helper4OpRec(index + 1, op, prices);
            int buy = -prices[index] + helper4OpRec(index + 1, op + 1, prices);
            return Math.max(skip, buy);
        } else {
            // Odd: SELL
            int skip = helper4OpRec(index + 1, op, prices);
            int sell = prices[index] + helper4OpRec(index + 1, op + 1, prices);
            return Math.max(skip, sell);
        }
    }

    // ------------------------------------------------------------------------
    // Step 2.2: 4-Op Top-Down Memoization (dp[n][4])
    // Note: Exactly 4 columns needed because op=4 is caught in the base case!
    // Time: O(n * 4) = O(n), Space: O(n * 4) table + O(n) recursion stack
    // ------------------------------------------------------------------------
    public int maxProfit4OpMemo(int[] prices) {
        int n = prices.length;
        if (n <= 1) return 0;

        int[][] dp = new int[n][4];
        for (int[] row : dp) Arrays.fill(row, -1);

        return helper4OpMemo(0, 0, prices, dp);
    }

    private int helper4OpMemo(int index, int op, int[] prices, int[][] dp) {
        // Base case catches op == 4 before any dp index access
        if (op == 4 || index == prices.length) return 0;
        if (dp[index][op] != -1) return dp[index][op];

        int profit;
        if (op % 2 == 0) {
            int skip = helper4OpMemo(index + 1, op, prices, dp);
            int buy = -prices[index] + helper4OpMemo(index + 1, op + 1, prices, dp);
            profit = Math.max(skip, buy);
        } else {
            int skip = helper4OpMemo(index + 1, op, prices, dp);
            int sell = prices[index] + helper4OpMemo(index + 1, op + 1, prices, dp);
            profit = Math.max(skip, sell);
        }

        return dp[index][op] = profit;
    }

    // ------------------------------------------------------------------------
    // Step 2.3: 4-Op Bottom-Up Tabulation (dp[n+1][5])
    // Why size 5? When op = 3 (Sell 2), op + 1 = 4.
    // Having column 4 initialized to 0 allows branchless transitions without if checks!
    // Time: O(n * 4) = O(n), Space: O(n * 5)
    // ------------------------------------------------------------------------
    public int maxProfit4OpTabulation(int[] prices) {
        int n = prices.length;
        if (n <= 1) return 0;

        int[][] dp = new int[n + 1][5];

        for (int i = n - 1; i >= 0; i--) {
            for (int op = 3; op >= 0; op--) {
                if (op % 2 == 0) {
                    // BUY
                    dp[i][op] = Math.max(dp[i + 1][op], -prices[i] + dp[i + 1][op + 1]);
                } else {
                    // SELL
                    dp[i][op] = Math.max(dp[i + 1][op], prices[i] + dp[i + 1][op + 1]);
                }
            }
        }

        return dp[0][0]; // Start at day 0 with operation 0 (Buy 1)
    }

    // ------------------------------------------------------------------------
    // Step 2.4: 4-Op Space Optimization (ahead[5] & curr[5])
    // Only 5 integers stored at any time!
    // Time: O(n), Space: O(1)
    // ------------------------------------------------------------------------
    public int maxProfit4OpSpaceOptimized(int[] prices) {
        int n = prices.length;
        if (n <= 1) return 0;

        int[] ahead = new int[5];
        int[] curr = new int[5];

        for (int i = n - 1; i >= 0; i--) {
            for (int op = 3; op >= 0; op--) {
                if (op % 2 == 0) {
                    curr[op] = Math.max(ahead[op], -prices[i] + ahead[op + 1]);
                } else {
                    curr[op] = Math.max(ahead[op], prices[i] + ahead[op + 1]);
                }
            }
            System.arraycopy(curr, 0, ahead, 0, 5);
        }

        return ahead[0];
    }

    // ========================================================================
    // PART 3: FORWARD 4-STATE VARIABLES (Micro-Optimization)
    // ========================================================================

    // ------------------------------------------------------------------------
    // Implementation: buy1, sell1, buy2, sell2
    // Time: O(n), Space: O(1) (4 integers)
    // ------------------------------------------------------------------------
    public int maxProfitForward4Vars(int[] prices) {
        if (prices.length <= 1) return 0;

        int buy1 = -prices[0];
        int sell1 = 0;
        int buy2 = -prices[0];
        int sell2 = 0;

        for (int i = 1; i < prices.length; i++) {
            buy1 = Math.max(buy1, -prices[i]);
            sell1 = Math.max(sell1, buy1 + prices[i]);
            buy2 = Math.max(buy2, sell1 - prices[i]);
            sell2 = Math.max(sell2, buy2 + prices[i]);
        }

        return sell2;
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public int maxProfitWithTrace(int[] prices) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Daily Prices: " + Arrays.toString(prices));

        int n = prices.length;
        if (n <= 1) return 0;

        int buy1 = -prices[0], sell1 = 0, buy2 = -prices[0], sell2 = 0;
        System.out.printf("  Day 00 (Price = %2d): buy1 = %3d | sell1 = %3d | buy2 = %3d | sell2 = %3d\n",
            prices[0], buy1, sell1, buy2, sell2);

        for (int i = 1; i < prices.length; i++) {
            int p = prices[i];
            buy1 = Math.max(buy1, -p);
            sell1 = Math.max(sell1, buy1 + p);
            buy2 = Math.max(buy2, sell1 - p);
            sell2 = Math.max(sell2, buy2 + p);

            System.out.printf("  Day %02d (Price = %2d): buy1 = %3d | sell1 = %3d | buy2 = %3d | sell2 = %3d\n",
                i, p, buy1, sell1, buy2, sell2);
        }

        System.out.println("  Final Result: Max Profit across 2 transactions = " + sell2);
        System.out.println("  ================================================");
        return sell2;
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        BestTimeToBuyAndSellStockIII solver = new BestTimeToBuyAndSellStockIII();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 123 - Best Time to Buy and Sell Stock III (DP-37)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.maxProfitWithTrace(new int[]{3, 3, 5, 0, 0, 3, 1, 4});
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: Two profitable transactions (3+3=6)",
                new int[]{3, 3, 5, 0, 0, 3, 1, 4}, 6),
            new TestCase("Example 2: Strictly ascending (single trade optimal)",
                new int[]{1, 2, 3, 4, 5}, 4),
            new TestCase("Example 3: Strictly descending (no profit)",
                new int[]{7, 6, 4, 3, 1}, 0),
            new TestCase("Single day (cannot trade)",
                new int[]{5}, 0),
            new TestCase("Two days ascending: [1, 2]",
                new int[]{1, 2}, 1),
            new TestCase("Two days descending: [2, 1]",
                new int[]{2, 1}, 0),
            new TestCase("Exactly two clean transactions: (4-1)+(7-2)=8",
                new int[]{1, 4, 2, 7}, 8),
            new TestCase("Three peaks capped to at most two trades",
                new int[]{1, 5, 2, 8, 3, 10}, 14),
            new TestCase("Flat prices",
                new int[]{2, 2, 2, 2}, 0),
            new TestCase("Volatile dip between peaks: (3-1)+(7-2)=7",
                new int[]{6, 1, 3, 2, 4, 7}, 7),
            new TestCase("All zero prices",
                new int[]{0, 0, 0}, 0),
            new TestCase("Large spread with two transactions",
                new int[]{10, 2, 100, 1, 200}, 297)
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];
            int res3DTab = solver.maxProfit3DTabulation(tc.prices);
            int res3DSpace = solver.maxProfit3DSpaceOptimized(tc.prices);
            int res3DMemo = solver.maxProfit3DMemo(tc.prices);
            int res3DRec = solver.maxProfit3DRec(tc.prices);

            int res4OpTab = solver.maxProfit4OpTabulation(tc.prices);
            int res4OpSpace = solver.maxProfit4OpSpaceOptimized(tc.prices);
            int res4OpMemo = solver.maxProfit4OpMemo(tc.prices);
            int res4OpRec = solver.maxProfit4OpRec(tc.prices);

            int resFwd = solver.maxProfitForward4Vars(tc.prices);

            boolean match3DTab = (res3DTab == tc.expected);
            boolean match3DSpace = (res3DSpace == tc.expected);
            boolean match3DMemo = (res3DMemo == tc.expected);
            boolean match3DRec = (res3DRec == tc.expected);

            boolean match4OpTab = (res4OpTab == tc.expected);
            boolean match4OpSpace = (res4OpSpace == tc.expected);
            boolean match4OpMemo = (res4OpMemo == tc.expected);
            boolean match4OpRec = (res4OpRec == tc.expected);

            boolean matchFwd = (resFwd == tc.expected);

            boolean allPass = match3DTab && match3DSpace && match3DMemo && match3DRec
                && match4OpTab && match4OpSpace && match4OpMemo && match4OpRec && matchFwd;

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
                System.out.println("    4-Op Tab:       " + res4OpTab + " (" + match4OpTab + ")");
                System.out.println("    4-Op Space-Opt: " + res4OpSpace + " (" + match4OpSpace + ")");
                System.out.println("    4-Op Memo:      " + res4OpMemo + " (" + match4OpMemo + ")");
                System.out.println("    4-Op Rec:       " + res4OpRec + " (" + match4OpRec + ")");
                System.out.println("    Forward 4-Var:  " + resFwd + " (" + matchFwd + ")");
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
        int[] prices;
        int expected;

        TestCase(String description, int[] prices, int expected) {
            this.description = description;
            this.prices = prices;
            this.expected = expected;
        }
    }
}
