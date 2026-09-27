package DynamicProgramming.Pattern05_DP_on_Stocks.Problem02_BestTimeToBuyAndSellStockII;

import java.util.*;

/**
 * ============================================================================
 * Problem: Best Time to Buy and Sell Stock II (LeetCode 122)
 * Category: Dynamic Programming - DP on Stocks (2-State Machine DP)
 * Difficulty: Medium
 * ============================================================================
 *
 * Problem Statement:
 * Given an integer array prices where prices[i] is the price of a given stock
 * on the i-th day. On each day, you may decide to buy and/or sell the stock.
 * You can only hold at most one share of the stock at any time. However, you can
 * buy it and immediately sell it on the same day. Find the maximum profit.
 *
 * State Machine Recurrence:
 * - canBuy == 1: max(notBuy: f(i+1, 1), buy: -prices[i] + f(i+1, 0))
 * - canBuy == 0: max(notSell: f(i+1, 0), sell: prices[i] + f(i+1, 1))
 *
 * Greedy Peak-Valley Duality:
 * Any multi-day gain (p_k - p_j) equals the sum of contiguous positive daily differences:
 * sum_(m = j+1)^k (prices[m] - prices[m-1]).
 * ============================================================================
 */
public class BestTimeToBuyAndSellStockII {

    // ========================================================================
    // Implementation 1: User's Space-Optimized State Machine (Staff Pick)
    // Time: O(n), Space: O(1)
    // ========================================================================
    public int maxProfitUserSpace(int[] prices) {
        if (prices.length <= 1) return 0;

        int buy = 0;
        int notBuy = prices[prices.length - 1];

        for (int i = prices.length - 2; i >= 0; i--) {
            notBuy = Math.max(notBuy, prices[i] + buy);
            buy = Math.max(buy, -prices[i] + notBuy);
        }

        return buy;
    }

    // ========================================================================
    // Implementation 2: User's 2D Tabulation DP
    // Time: O(n), Space: O(n)
    // ========================================================================
    public int maxProfitUserTabulation(int[] prices) {
        int n = prices.length;
        if (n <= 1) return 0;

        int[][] dp = new int[n][2];
        dp[n - 1][1] = 0;
        dp[n - 1][0] = prices[n - 1];

        for (int i = n - 2; i >= 0; i--) {
            dp[i][0] = Math.max(dp[i + 1][0], prices[i] + dp[i + 1][1]);
            dp[i][1] = Math.max(dp[i + 1][1], -prices[i] + dp[i + 1][0]);
        }

        return dp[0][1];
    }

    // ========================================================================
    // Implementation 3: User's Top-Down Memoization
    // Time: O(n), Space: O(n) table + O(n) recursion stack
    // ========================================================================
    public int maxProfitUserMemo(int[] prices) {
        int[][] dp = new int[prices.length][2];
        for (int[] arr : dp) Arrays.fill(arr, -1);
        return maxProfitHelperMemo(prices, 0, 1, dp);
    }

    private int maxProfitHelperMemo(int[] prices, int index, int canBuy, int[][] dp) {
        if (index == prices.length) return 0;
        if (dp[index][canBuy] != -1) return dp[index][canBuy];

        int profit;
        if (canBuy == 1) {
            profit = Math.max(
                maxProfitHelperMemo(prices, index + 1, 1, dp),
                -prices[index] + maxProfitHelperMemo(prices, index + 1, 0, dp)
            );
        } else {
            profit = Math.max(
                maxProfitHelperMemo(prices, index + 1, 0, dp),
                prices[index] + maxProfitHelperMemo(prices, index + 1, 1, dp)
            );
        }

        return dp[index][canBuy] = profit;
    }

    // ========================================================================
    // Implementation 4: User's Pure Recursion
    // Time: O(2^n), Space: O(n) call stack
    // ========================================================================
    public int maxProfitUserRec(int[] prices) {
        return maxProfitHelperRec(prices, 0, 1);
    }

    private int maxProfitHelperRec(int[] prices, int index, int canBuy) {
        if (index == prices.length) return 0;

        int profit;
        if (canBuy == 1) {
            profit = Math.max(
                maxProfitHelperRec(prices, index + 1, 1),
                -prices[index] + maxProfitHelperRec(prices, index + 1, 0)
            );
        } else {
            profit = Math.max(
                maxProfitHelperRec(prices, index + 1, 0),
                prices[index] + maxProfitHelperRec(prices, index + 1, 1)
            );
        }

        return profit;
    }

    // ========================================================================
    // Implementation 5: Peak-Valley Greedy Approach
    // Time: O(n), Space: O(1)
    // ========================================================================
    public int maxProfitGreedy(int[] prices) {
        int maxProfit = 0;
        for (int i = 1; i < prices.length; i++) {
            if (prices[i] > prices[i - 1]) {
                maxProfit += prices[i] - prices[i - 1];
            }
        }
        return maxProfit;
    }

    // ========================================================================
    // Visual Trace Helper: Step-by-Step State Transition Tracer
    // ========================================================================
    public int maxProfitWithTrace(int[] prices) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Daily Prices: " + Arrays.toString(prices));

        int n = prices.length;
        int aheadBuy = 0;
        int aheadNotBuy = 0;

        System.out.println("  Initial Boundary State (Day " + n + "): aheadBuy = 0, aheadNotBuy = 0");

        for (int i = n - 1; i >= 0; i--) {
            int price = prices[i];
            int currBuy = Math.max(aheadBuy, -price + aheadNotBuy);
            int currNotBuy = Math.max(aheadNotBuy, price + aheadBuy);

            System.out.printf("  Day %02d (Price = %2d): Buy State = max(%2d, -%2d + %2d) = %2d | Sell State = max(%2d, +%2d + %2d) = %2d\n",
                i, price, aheadBuy, price, aheadNotBuy, currBuy, aheadNotBuy, price, aheadBuy, currNotBuy);

            aheadBuy = currBuy;
            aheadNotBuy = currNotBuy;
        }

        System.out.println("  Final Result: Max Profit = " + aheadBuy);
        System.out.println("  ================================================");
        return aheadBuy;
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        BestTimeToBuyAndSellStockII solver = new BestTimeToBuyAndSellStockII();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 122 - Best Time to Buy and Sell Stock II (DP-36)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.maxProfitWithTrace(new int[]{7, 1, 5, 3, 6, 4});
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: Multiple profitable transactions",
                new int[]{7, 1, 5, 3, 6, 4}, 7),
            new TestCase("Example 2: Strictly ascending (continuous profit)",
                new int[]{1, 2, 3, 4, 5}, 4),
            new TestCase("Example 3: Strictly descending (no profit)",
                new int[]{7, 6, 4, 3, 1}, 0),
            new TestCase("Single day (cannot trade)",
                new int[]{5}, 0),
            new TestCase("Two days ascending: [1, 10]",
                new int[]{1, 10}, 9),
            new TestCase("Two days descending: [10, 1]",
                new int[]{10, 1}, 0),
            new TestCase("Alternating zig-zag price curve",
                new int[]{1, 5, 2, 8, 3, 10}, 17), // (5-1) + (8-2) + (10-3) = 4 + 6 + 7 = 17
            new TestCase("Flat prices (no price fluctuations)",
                new int[]{3, 3, 3, 3}, 0),
            new TestCase("Valleys with plateaus: [1, 3, 3, 5]",
                new int[]{1, 3, 3, 5}, 4),
            new TestCase("Dip and recover: [2, 1, 4, 5, 2, 9, 7]",
                new int[]{2, 1, 4, 5, 2, 9, 7}, 11), // (5-1) + (9-2) = 4 + 7 = 11
            new TestCase("All zero prices",
                new int[]{0, 0, 0}, 0),
            new TestCase("Large spread transactions",
                new int[]{10, 1, 100, 2, 200}, 297) // (100-1) + (200-2) = 99 + 198 = 297
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];
            int resSpace = solver.maxProfitUserSpace(tc.prices);
            int resTab = solver.maxProfitUserTabulation(tc.prices);
            int resMemo = solver.maxProfitUserMemo(tc.prices);
            int resGreedy = solver.maxProfitGreedy(tc.prices);
            int resRec = solver.maxProfitUserRec(tc.prices);

            boolean matchSpace = (resSpace == tc.expected);
            boolean matchTab = (resTab == tc.expected);
            boolean matchMemo = (resMemo == tc.expected);
            boolean matchGreedy = (resGreedy == tc.expected);
            boolean matchRec = (resRec == tc.expected);

            boolean allPass = matchSpace && matchTab && matchMemo && matchGreedy && matchRec;

            System.out.printf("Test %02d: %-52s | Expected: %-4d | Actual: %-4d | %s\n",
                (i + 1),
                tc.description,
                tc.expected,
                resSpace,
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    User Space:  " + resSpace + " (" + matchSpace + ")");
                System.out.println("    User Tab:    " + resTab + " (" + matchTab + ")");
                System.out.println("    User Memo:   " + resMemo + " (" + matchMemo + ")");
                System.out.println("    Greedy:      " + resGreedy + " (" + matchGreedy + ")");
                System.out.println("    User Rec:    " + resRec + " (" + matchRec + ")");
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
