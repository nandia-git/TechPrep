package DynamicProgramming.Pattern05_DP_on_Stocks.Problem01_BestTimeToBuyAndSellStock;

import java.util.*;

/**
 * ============================================================================
 * Problem: Best Time to Buy and Sell Stock (LeetCode 121)
 * Category: Dynamic Programming - DP on Stocks / State Machine Foundation
 * Difficulty: Easy
 * ============================================================================
 *
 * Problem Statement:
 * You are given an array prices where prices[i] is the price of a given stock
 * on the i-th day. You want to maximize your profit by choosing a single day
 * to buy one stock and choosing a different day in the future to sell that stock.
 * Return the maximum profit you can achieve. If no profit is possible, return 0.
 *
 * Core Invariant:
 * If selling on day i, the best buy price is min(prices[0 ... i - 1]).
 *
 * State Machine Perspective (Bridge to Stock II - VI):
 * - hold:    max(hold, -prices[i])           // buy stock once
 * - notHold: max(notHold, hold + prices[i])  // sell stock once
 * ============================================================================
 */
public class BestTimeToBuyAndSellStock {

    // ========================================================================
    // Implementation 1: User's Two-Pass Prefix Array Solution
    // Time: O(n), Space: O(n)
    // ========================================================================
    public int maxProfitUser(int[] prices) {
        if (prices.length <= 1) return 0;

        int[] prefix = new int[prices.length];
        int min = prices[0];

        for (int i = 1; i < prefix.length; i++) {
            min = Math.min(min, prices[i - 1]);
            prefix[i] = min;
        }

        int maxProfit = 0;

        for (int i = 1; i < prefix.length; i++) {
            maxProfit = Math.max(maxProfit, prices[i] - prefix[i]);
        }

        return maxProfit;
    }

    // ========================================================================
    // Implementation 2: One-Pass Greedy / Prefix DP (Optimal)
    // Time: O(n), Space: O(1)
    // ========================================================================
    public int maxProfitOptimal(int[] prices) {
        int minPrice = Integer.MAX_VALUE;
        int maxProfit = 0;

        for (int price : prices) {
            if (price < minPrice) {
                minPrice = price;
            } else {
                maxProfit = Math.max(maxProfit, price - minPrice);
            }
        }

        return maxProfit;
    }

    // ========================================================================
    // Implementation 3: 2-State Machine DP (Foundation for LC 122, 123, 188)
    // Time: O(n), Space: O(1)
    // ========================================================================
    public int maxProfitStateMachine(int[] prices) {
        if (prices.length <= 1) return 0;

        int hold = -prices[0]; // Profit having bought on day 0
        int notHold = 0;       // Profit having sold / never bought

        for (int i = 1; i < prices.length; i++) {
            notHold = Math.max(notHold, hold + prices[i]);
            hold = Math.max(hold, -prices[i]); // Can only buy once from 0 cash!
        }

        return notHold;
    }

    // ========================================================================
    // Implementation 4: Kadane's Algorithm Equivalence (Maximum Subarray Sum)
    // Time: O(n), Space: O(1)
    // ========================================================================
    public int maxProfitKadane(int[] prices) {
        int maxCur = 0;
        int maxSoFar = 0;

        for (int i = 1; i < prices.length; i++) {
            int diff = prices[i] - prices[i - 1];
            maxCur = Math.max(0, maxCur + diff);
            maxSoFar = Math.max(maxSoFar, maxCur);
        }

        return maxSoFar;
    }

    // ========================================================================
    // Implementation 5: Brute Force (All Pairs)
    // Time: O(n^2), Space: O(1)
    // ========================================================================
    public int maxProfitBrute(int[] prices) {
        int maxProfit = 0;
        for (int i = 0; i < prices.length; i++) {
            for (int j = i + 1; j < prices.length; j++) {
                maxProfit = Math.max(maxProfit, prices[j] - prices[i]);
            }
        }
        return maxProfit;
    }

    // ========================================================================
    // Visual Trace Helper: Step-by-Step State Machine & Extremum Tracer
    // ========================================================================
    public int maxProfitWithTrace(int[] prices) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Daily Prices: " + Arrays.toString(prices));

        int minPrice = Integer.MAX_VALUE;
        int maxProfit = 0;
        int bestBuyDay = 0;
        int bestSellDay = 0;
        int curBuyDay = 0;

        for (int i = 0; i < prices.length; i++) {
            int price = prices[i];
            if (price < minPrice) {
                minPrice = price;
                curBuyDay = i;
                System.out.println("  Day " + i + " (Price = " + price + "): New Minimum Buy Price found: " + minPrice);
            } else {
                int potentialProfit = price - minPrice;
                System.out.println("  Day " + i + " (Price = " + price + "): Sell Candidate -> Profit = " + price + " - " + minPrice + " = " + potentialProfit);
                if (potentialProfit > maxProfit) {
                    maxProfit = potentialProfit;
                    bestBuyDay = curBuyDay;
                    bestSellDay = i;
                    System.out.println("    >>> New Global Max Profit Updated: " + maxProfit + " (Buy Day " + bestBuyDay + ", Sell Day " + bestSellDay + ")");
                }
            }
        }

        System.out.println("  Final Result: Max Profit = " + maxProfit + " (Buy at " + (maxProfit > 0 ? prices[bestBuyDay] : 0) + ", Sell at " + (maxProfit > 0 ? prices[bestSellDay] : 0) + ")");
        System.out.println("  ================================================");
        return maxProfit;
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        BestTimeToBuyAndSellStock solver = new BestTimeToBuyAndSellStock();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 121 - Best Time to Buy and Sell Stock (DP-35)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.maxProfitWithTrace(new int[]{7, 1, 5, 3, 6, 4});
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: Classic peak after dip",
                new int[]{7, 1, 5, 3, 6, 4}, 5),
            new TestCase("Example 2: Strictly descending prices (no profit)",
                new int[]{7, 6, 4, 3, 1}, 0),
            new TestCase("Single day (cannot trade)",
                new int[]{5}, 0),
            new TestCase("Two days ascending: [1, 2]",
                new int[]{1, 2}, 1),
            new TestCase("Two days descending: [2, 1]",
                new int[]{2, 1}, 0),
            new TestCase("Flat prices (no price change)",
                new int[]{3, 3, 3, 3}, 0),
            new TestCase("V-shape with dip at end: [2, 4, 1]",
                new int[]{2, 4, 1}, 2),
            new TestCase("Multiple local peaks: buy at 2, sell at 6",
                new int[]{3, 2, 6, 5, 0, 3}, 4),
            new TestCase("Buy on day 0, sell at the end",
                new int[]{1, 2, 3, 4, 5, 100}, 99),
            new TestCase("Late dip with smaller recovery: [2, 1, 2, 0, 1]",
                new int[]{2, 1, 2, 0, 1}, 1),
            new TestCase("All zero prices",
                new int[]{0, 0, 0}, 0),
            new TestCase("Extreme dip followed by rocket: [10, 9, 8, 2, 100]",
                new int[]{10, 9, 8, 2, 100}, 98)
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];
            int resUser = solver.maxProfitUser(tc.prices);
            int resOpt = solver.maxProfitOptimal(tc.prices);
            int resState = solver.maxProfitStateMachine(tc.prices);
            int resKadane = solver.maxProfitKadane(tc.prices);
            int resBrute = solver.maxProfitBrute(tc.prices);

            boolean matchUser = (resUser == tc.expected);
            boolean matchOpt = (resOpt == tc.expected);
            boolean matchState = (resState == tc.expected);
            boolean matchKadane = (resKadane == tc.expected);
            boolean matchBrute = (resBrute == tc.expected);

            boolean allPass = matchUser && matchOpt && matchState && matchKadane && matchBrute;

            System.out.printf("Test %02d: %-52s | Expected: %-4d | Actual: %-4d | %s\n",
                (i + 1),
                tc.description,
                tc.expected,
                resOpt,
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    User Prefix: " + resUser + " (" + matchUser + ")");
                System.out.println("    Optimal:     " + resOpt + " (" + matchOpt + ")");
                System.out.println("    State Mach:  " + resState + " (" + matchState + ")");
                System.out.println("    Kadane:      " + resKadane + " (" + matchKadane + ")");
                System.out.println("    Brute:       " + resBrute + " (" + matchBrute + ")");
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
