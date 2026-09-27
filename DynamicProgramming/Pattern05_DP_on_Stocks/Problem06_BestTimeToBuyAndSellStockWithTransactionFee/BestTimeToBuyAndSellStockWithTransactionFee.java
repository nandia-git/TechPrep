package DynamicProgramming.Pattern05_DP_on_Stocks.Problem06_BestTimeToBuyAndSellStockWithTransactionFee;

import java.util.*;

/**
 * ============================================================================
 * Problem: Best Time to Buy and Sell Stock with Transaction Fee (LeetCode 714)
 * Category: Dynamic Programming - DP on Stocks (Infinite Trades with Friction Fee)
 * Difficulty: Medium
 * ============================================================================
 *
 * Core Mental Models:
 *
 * 1. Infinite Transactions:
 *    - No 'tnxLeft' dimension needed! State is purely (index, canBuy).
 *
 * 2. Flat Transaction Fee:
 *    - Fee is paid once per complete transaction (Buy + Sell pair).
 *    - Can be deducted either on BUY: (-prices[i] - fee + f(i+1, 0))
 *    - Or on SELL: (prices[i] - fee + f(i+1, 1))
 *    - Both are mathematically equivalent!
 *
 * 3. Space Optimization:
 *    - Ahead array takes only 2 integers: ahead[2] (ahead[1] for buy, ahead[0] for sell).
 *    - Can be compressed down to 2 scalar variables: 'hold' and 'cash'.
 * ============================================================================
 */
public class BestTimeToBuyAndSellStockWithTransactionFee {

    // ========================================================================
    // Implementation 1: Pure Recursion (Fee Deducted on Buy)
    // Time: O(2^n), Space: O(n) call stack
    // ========================================================================
    public int maxProfitRec(int[] prices, int fee) {
        if (prices == null || prices.length <= 1) return 0;
        return helperRec(0, 1, fee, prices);
    }

    private int helperRec(int index, int canBuy, int fee, int[] prices) {
        if (index == prices.length) return 0;

        if (canBuy == 1) {
            int skip = helperRec(index + 1, 1, fee, prices);
            int buy = -prices[index] - fee + helperRec(index + 1, 0, fee, prices);
            return Math.max(skip, buy);
        } else {
            int skip = helperRec(index + 1, 0, fee, prices);
            int sell = prices[index] + helperRec(index + 1, 1, fee, prices);
            return Math.max(skip, sell);
        }
    }

    // ========================================================================
    // Implementation 2: Pure Recursion (Fee Deducted on Sell)
    // Demonstrates that fee placement on buy vs sell yields identical results!
    // Time: O(2^n), Space: O(n) call stack
    // ========================================================================
    public int maxProfitRecFeeOnSell(int[] prices, int fee) {
        if (prices == null || prices.length <= 1) return 0;
        return helperRecFeeOnSell(0, 1, fee, prices);
    }

    private int helperRecFeeOnSell(int index, int canBuy, int fee, int[] prices) {
        if (index == prices.length) return 0;

        if (canBuy == 1) {
            int skip = helperRecFeeOnSell(index + 1, 1, fee, prices);
            int buy = -prices[index] + helperRecFeeOnSell(index + 1, 0, fee, prices);
            return Math.max(skip, buy);
        } else {
            int skip = helperRecFeeOnSell(index + 1, 0, fee, prices);
            int sell = prices[index] - fee + helperRecFeeOnSell(index + 1, 1, fee, prices);
            return Math.max(skip, sell);
        }
    }

    // ========================================================================
    // Implementation 3: Top-Down Memoization (dp[n][2])
    // Time: O(n), Space: O(n) table + O(n) recursion stack
    // ========================================================================
    public int maxProfitMemo(int[] prices, int fee) {
        if (prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][] dp = new int[n][2];
        for (int[] row : dp) Arrays.fill(row, -1);

        return helperMemo(0, 1, fee, prices, dp);
    }

    private int helperMemo(int index, int canBuy, int fee, int[] prices, int[][] dp) {
        if (index == prices.length) return 0;
        if (dp[index][canBuy] != -1) return dp[index][canBuy];

        int profit;
        if (canBuy == 1) {
            int skip = helperMemo(index + 1, 1, fee, prices, dp);
            int buy = -prices[index] - fee + helperMemo(index + 1, 0, fee, prices, dp);
            profit = Math.max(skip, buy);
        } else {
            int skip = helperMemo(index + 1, 0, fee, prices, dp);
            int sell = prices[index] + helperMemo(index + 1, 1, fee, prices, dp);
            profit = Math.max(skip, sell);
        }

        return dp[index][canBuy] = profit;
    }

    // ========================================================================
    // Implementation 4: Bottom-Up Tabulation (dp[n+1][2])
    // Time: O(n), Space: O(n)
    // ========================================================================
    public int maxProfitTabulation(int[] prices, int fee) {
        if (prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][] dp = new int[n + 1][2];

        for (int i = n - 1; i >= 0; i--) {
            dp[i][1] = Math.max(dp[i + 1][1], -prices[i] - fee + dp[i + 1][0]);
            dp[i][0] = Math.max(dp[i + 1][0], prices[i] + dp[i + 1][1]);
        }

        return dp[0][1];
    }

    // ========================================================================
    // Implementation 5: Space Optimization with 1D Array (ahead[2] & curr[2])
    // User's solution: Storing only 4 integers!
    // Time: O(n), Space: O(1)
    // ========================================================================
    public int maxProfitSpaceOptimized(int[] prices, int fee) {
        if (prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[] ahead = new int[2];
        int[] curr = new int[2];

        for (int i = n - 1; i >= 0; i--) {
            curr[1] = Math.max(ahead[1], -prices[i] - fee + ahead[0]);
            curr[0] = Math.max(ahead[0], prices[i] + ahead[1]);

            ahead[0] = curr[0];
            ahead[1] = curr[1];
        }

        return ahead[1];
    }

    // ========================================================================
    // Implementation 6: Optimal 2-Variable Forward State Machine (cash & hold)
    // Time: O(n), Space: O(1) (2 scalar variables)
    // ========================================================================
    public int maxProfitTwoVariables(int[] prices, int fee) {
        if (prices == null || prices.length <= 1) return 0;

        int hold = -prices[0];
        int cash = 0;

        for (int i = 1; i < prices.length; i++) {
            hold = Math.max(hold, cash - prices[i]);
            cash = Math.max(cash, hold + prices[i] - fee);
        }

        return cash;
    }

    // ========================================================================
    // Implementation 7: Greedy Effective Price Tracking
    // Time: O(n), Space: O(1)
    // ========================================================================
    public int maxProfitGreedy(int[] prices, int fee) {
        if (prices == null || prices.length <= 1) return 0;

        int profit = 0;
        int minPrice = prices[0] + fee;

        for (int i = 1; i < prices.length; i++) {
            if (prices[i] + fee < minPrice) {
                minPrice = prices[i] + fee; // Cheaper day to initiate trade
            } else if (prices[i] > minPrice) {
                profit += prices[i] - minPrice;
                minPrice = prices[i]; // Extended hold position (no second fee)
            }
        }

        return profit;
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public int maxProfitWithTrace(int[] prices, int fee) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Fee = " + fee + " | Daily Prices: " + Arrays.toString(prices));

        if (prices == null || prices.length <= 1) {
            System.out.println("  Base case: Max Profit = 0");
            System.out.println("  ================================================");
            return 0;
        }

        int hold = -prices[0];
        int cash = 0;
        System.out.printf("  Day 00 (Price = %2d): hold = %3d | cash = %3d\n", prices[0], hold, cash);

        for (int i = 1; i < prices.length; i++) {
            int p = prices[i];
            hold = Math.max(hold, cash - p);
            cash = Math.max(cash, hold + p - fee);
            System.out.printf("  Day %02d (Price = %2d): hold = %3d | cash = %3d\n", i, p, hold, cash);
        }

        System.out.println("  Final Result: Max Profit = " + cash);
        System.out.println("  ================================================");
        return cash;
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        BestTimeToBuyAndSellStockWithTransactionFee solver = new BestTimeToBuyAndSellStockWithTransactionFee();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 714 - Best Time to Buy and Sell Stock with Fee (DP-40)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.maxProfitWithTrace(new int[]{1, 3, 2, 8, 4, 9}, 2);
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: Multiple profitable trades: (8-1-2)+(9-4-2)=8",
                new int[]{1, 3, 2, 8, 4, 9}, 2, 8),
            new TestCase("Example 2: Single trade optimal: (10-1-3)=6",
                new int[]{1, 3, 7, 5, 10, 3}, 3, 6),
            new TestCase("Fee = 0: Reduces to Stock II (greedy sum = 4)",
                new int[]{1, 2, 3, 4, 5}, 0, 4),
            new TestCase("Large fee exceeds all price deltas (no trades)",
                new int[]{1, 3, 2, 8}, 10, 0),
            new TestCase("Single day price (cannot trade)",
                new int[]{5}, 2, 0),
            new TestCase("Empty prices array",
                new int[]{}, 2, 0),
            new TestCase("Strictly descending (no trade profitable)",
                new int[]{9, 8, 7, 5, 2}, 2, 0),
            new TestCase("Strictly ascending with fee: (5-1)-2=2",
                new int[]{1, 2, 3, 4, 5}, 2, 2),
            new TestCase("Sawtooth ripples smaller than fee: delta 1 <= fee 2",
                new int[]{1, 2, 1, 2, 1, 2}, 2, 0),
            new TestCase("Sawtooth ripples larger than fee: delta 4 > fee 2",
                new int[]{1, 5, 1, 5}, 2, 4), // (5-1-2)+(5-1-2) = 2+2=4
            new TestCase("Flat prices with fee",
                new int[]{3, 3, 3, 3}, 1, 0),
            new TestCase("Multi-peak volatile array",
                new int[]{1, 4, 6, 2, 8, 3, 10, 14}, 3, 13) // (6-1-3)+(8-2-3)+(14-3-3) = 2+3+8 = 13
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int resRec = solver.maxProfitRec(tc.prices, tc.fee);
            int resRecSell = solver.maxProfitRecFeeOnSell(tc.prices, tc.fee);
            int resMemo = solver.maxProfitMemo(tc.prices, tc.fee);
            int resTab = solver.maxProfitTabulation(tc.prices, tc.fee);
            int resSpace = solver.maxProfitSpaceOptimized(tc.prices, tc.fee);
            int resTwoVars = solver.maxProfitTwoVariables(tc.prices, tc.fee);
            int resGreedy = solver.maxProfitGreedy(tc.prices, tc.fee);

            boolean matchRec = (resRec == tc.expected);
            boolean matchRecSell = (resRecSell == tc.expected);
            boolean matchMemo = (resMemo == tc.expected);
            boolean matchTab = (resTab == tc.expected);
            boolean matchSpace = (resSpace == tc.expected);
            boolean matchTwoVars = (resTwoVars == tc.expected);
            boolean matchGreedy = (resGreedy == tc.expected);

            boolean allPass = matchRec && matchRecSell && matchMemo && matchTab
                && matchSpace && matchTwoVars && matchGreedy;

            System.out.printf("Test %02d: %-52s | Expected: %-4d | Actual: %-4d | %s\n",
                (i + 1),
                tc.description,
                tc.expected,
                resTab,
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    Rec (Fee on Buy):  " + resRec + " (" + matchRec + ")");
                System.out.println("    Rec (Fee on Sell): " + resRecSell + " (" + matchRecSell + ")");
                System.out.println("    Memo:              " + resMemo + " (" + matchMemo + ")");
                System.out.println("    Tabulation:        " + resTab + " (" + matchTab + ")");
                System.out.println("    Space-Optimized:   " + resSpace + " (" + matchSpace + ")");
                System.out.println("    Two Variables:     " + resTwoVars + " (" + matchTwoVars + ")");
                System.out.println("    Greedy:            " + resGreedy + " (" + matchGreedy + ")");
            } else {
                passedTests++;
            }
        }

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%.1f%%)\n",
            passedTests, totalTests, (passedTests * 100.0) / totalTests);
        System.out.println("----------------------------------------------------------------------------");

        if (passedTests == totalTests) {
            System.out.println(">> ALL TEST CASES PASSED ACROSS ALL 7 IMPLEMENTATIONS (100% PASS)!\n");
        } else {
            System.err.println(">> SOME TEST CASES FAILED!");
            System.exit(1);
        }
    }

    private static class TestCase {
        String description;
        int[] prices;
        int fee;
        int expected;

        TestCase(String description, int[] prices, int fee, int expected) {
            this.description = description;
            this.prices = prices;
            this.fee = fee;
            this.expected = expected;
        }
    }
}
