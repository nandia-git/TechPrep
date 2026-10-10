package DynamicProgramming.Pattern05_DP_on_Stocks.Problem05_BestTimeToBuyAndSellStockWithCooldown;

import java.util.*;

/**
 * ============================================================================
 * Problem: Best Time to Buy and Sell Stock with Cooldown (LeetCode 309)
 * Category: Dynamic Programming - DP on Stocks (Cooldown State Machine)
 * Difficulty: Medium
 * ============================================================================
 *
 * Core Mental Models:
 *
 * Model 1: Explicit 3-State Finite State Machine (User's Intuitive Model):
 *   - State 0 (HOLDING): Own stock. Choices: keep holding or sell -> State 1.
 *   - State 1 (COOLDOWN): Sold yesterday. Must rest 1 day -> State 2.
 *   - State 2 (READY_TO_BUY): Cash in hand. Choices: stay idle or buy -> State 0.
 *
 * Model 2: 2-State with Index Skip (index + 2 on Sell):
 *   - When selling, jump directly to index + 2 to skip the cooldown day.
 *
 * Model 3: Forward 3-Variable State Machine:
 *   - hold, sold, rest
 * ============================================================================
 */
public class BestTimeToBuyAndSellStockWithCooldown {

    // ========================================================================
    // Model 1: 3-State Pure Recursion
    // Time: O(2^n), Space: O(n) call stack
    // ========================================================================
    public int maxProfitRec(int[] prices) {
        if (prices == null || prices.length <= 1) return 0;
        return helperRec(0, 2, prices);
    }

    private int helperRec(int index, int state, int[] prices) {
        if (index == prices.length) return 0;

        if (state == 0) {
            // HOLDING: hold or sell -> cooldown (state 1)
            int skip = helperRec(index + 1, 0, prices);
            int sell = prices[index] + helperRec(index + 1, 1, prices);
            return Math.max(skip, sell);
        } else if (state == 1) {
            // COOLDOWN: mandatory rest day -> ready to buy (state 2)
            return helperRec(index + 1, 2, prices);
        } else {
            // READY_TO_BUY: stay cash or buy -> holding (state 0)
            int skip = helperRec(index + 1, 2, prices);
            int buy = -prices[index] + helperRec(index + 1, 0, prices);
            return Math.max(skip, buy);
        }
    }

    // ========================================================================
    // Model 1: 3-State Top-Down Memoization (dp[n][3])
    // Time: O(n * 3) = O(n), Space: O(n * 3) table + O(n) recursion stack
    // ========================================================================
    public int maxProfitMemo(int[] prices) {
        if (prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][] dp = new int[n][3];
        for (int[] row : dp) Arrays.fill(row, -1);

        return helperMemo(0, 2, prices, dp);
    }

    private int helperMemo(int index, int state, int[] prices, int[][] dp) {
        if (index == prices.length) return 0;
        if (dp[index][state] != -1) return dp[index][state];

        int profit;
        if (state == 0) {
            int skip = helperMemo(index + 1, 0, prices, dp);
            int sell = prices[index] + helperMemo(index + 1, 1, prices, dp);
            profit = Math.max(skip, sell);
        } else if (state == 1) {
            profit = helperMemo(index + 1, 2, prices, dp);
        } else {
            int skip = helperMemo(index + 1, 2, prices, dp);
            int buy = -prices[index] + helperMemo(index + 1, 0, prices, dp);
            profit = Math.max(skip, buy);
        }

        return dp[index][state] = profit;
    }

    // ========================================================================
    // Model 1: 3-State Bottom-Up Tabulation (dp[n+1][3])
    // Time: O(n * 3) = O(n), Space: O(n * 3)
    // ========================================================================
    public int maxProfitTabulation(int[] prices) {
        if (prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][] dp = new int[n + 1][3];

        for (int i = n - 1; i >= 0; i--) {
            dp[i][0] = Math.max(dp[i + 1][0], prices[i] + dp[i + 1][1]);
            dp[i][1] = dp[i + 1][2];
            dp[i][2] = Math.max(dp[i + 1][2], -prices[i] + dp[i + 1][0]);
        }

        return dp[0][2];
    }

    // ========================================================================
    // Model 1: 3-State Space Optimization (ahead[3] & curr[3])
    // User's solution: Storing only 6 integers!
    // Time: O(n), Space: O(1)
    // ========================================================================
    public int maxProfitSpaceOptimized(int[] prices) {
        if (prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[] ahead = new int[3];
        int[] curr = new int[3];

        for (int i = n - 1; i >= 0; i--) {
            curr[0] = Math.max(ahead[0], prices[i] + ahead[1]);
            curr[1] = ahead[2];
            curr[2] = Math.max(ahead[2], -prices[i] + ahead[0]);

            ahead[0] = curr[0];
            ahead[1] = curr[1];
            ahead[2] = curr[2];
        }

        return ahead[2];
    }

    // ========================================================================
    // Model 2: 2-State with Index Skip (index + 2 on Sell)
    // Time: O(n), Space: O(n)
    // ========================================================================
    public int maxProfit2StateSkipTabulation(int[] prices) {
        if (prices == null || prices.length <= 1) return 0;
        int n = prices.length;

        int[][] dp = new int[n + 2][2];

        for (int i = n - 1; i >= 0; i--) {
            dp[i][1] = Math.max(dp[i + 1][1], -prices[i] + dp[i + 1][0]);
            dp[i][0] = Math.max(dp[i + 1][0], prices[i] + dp[i + 2][1]);
        }

        return dp[0][1];
    }

    // ========================================================================
    // Model 3: Forward 3-Variable State Machine (hold, sold, rest)
    // Time: O(n), Space: O(1) (3 scalar variables)
    // ========================================================================
    public int maxProfitThreeVars(int[] prices) {
        if (prices == null || prices.length <= 1) return 0;

        int hold = -prices[0];
        int sold = 0;
        int rest = 0;

        for (int i = 1; i < prices.length; i++) {
            int prevHold = hold;
            int prevSold = sold;

            hold = Math.max(prevHold, rest - prices[i]);
            sold = prevHold + prices[i];
            rest = Math.max(rest, prevSold);
        }

        return Math.max(sold, rest);
    }

    // ========================================================================
    // Visual Trace Helper
    // ========================================================================
    public int maxProfitWithTrace(int[] prices) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Daily Prices: " + Arrays.toString(prices));

        if (prices == null || prices.length <= 1) {
            System.out.println("  Base case: Max Profit = 0");
            System.out.println("  ================================================");
            return 0;
        }

        int hold = -prices[0], sold = 0, rest = 0;
        System.out.printf("  Day 00 (Price = %2d): hold = %3d | sold = %3d | rest = %3d\n",
            prices[0], hold, sold, rest);

        for (int i = 1; i < prices.length; i++) {
            int p = prices[i];
            int prevHold = hold;
            int prevSold = sold;

            hold = Math.max(prevHold, rest - p);
            sold = prevHold + p;
            rest = Math.max(rest, prevSold);

            System.out.printf("  Day %02d (Price = %2d): hold = %3d | sold = %3d | rest = %3d\n",
                i, p, hold, sold, rest);
        }

        int result = Math.max(sold, rest);
        System.out.println("  Final Result: Max Profit = " + result);
        System.out.println("  ================================================");
        return result;
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        BestTimeToBuyAndSellStockWithCooldown solver = new BestTimeToBuyAndSellStockWithCooldown();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 309 - Best Time to Buy and Sell Stock with Cooldown");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.maxProfitWithTrace(new int[]{1, 2, 3, 0, 2});
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: Buy(1),Sell(2),Cooldown,Buy(0),Sell(2) = 3",
                new int[]{1, 2, 3, 0, 2}, 3),
            new TestCase("Example 2: Single day (no trades possible)",
                new int[]{1}, 0),
            new TestCase("Empty prices array",
                new int[]{}, 0),
            new TestCase("Two days ascending: [1, 2] -> Profit 1",
                new int[]{1, 2}, 1),
            new TestCase("Two days descending: [2, 1] -> Profit 0",
                new int[]{2, 1}, 0),
            new TestCase("Strictly ascending: [1, 2, 3, 4, 5] -> Single hold gives 4",
                new int[]{1, 2, 3, 4, 5}, 4),
            new TestCase("Strictly descending: [7, 6, 4, 3, 1] -> Profit 0",
                new int[]{7, 6, 4, 3, 1}, 0),
            new TestCase("Cooldown forced choice: Sell at 3, skip 2, buy at 0, sell at 4 = (3-1)+(4-0)=6",
                new int[]{1, 3, 2, 0, 4}, 6),
            new TestCase("Flat prices: [2, 2, 2, 2] -> Profit 0",
                new int[]{2, 2, 2, 2}, 0),
            new TestCase("Multiple peaks with cooldown skipping alternate peak",
                new int[]{1, 4, 2, 5, 3, 8}, 8), // Buy 1, Sell 4 (cool 2); Buy 3, Sell 8: 3 + 5 = 8
            new TestCase("Large spread: [6, 1, 3, 2, 4, 7] -> Profit 6",
                new int[]{6, 1, 3, 2, 4, 7}, 6),
            new TestCase("Alternating peaks: [1, 2, 1, 2, 1, 2] -> Profit 1",
                new int[]{1, 2, 1, 2, 1, 2}, 1) // Buy 1, sell 2 (profit 1); day 2 cool; day 3 buy 1, day 4 cool... wait!
        };

        // Fix expected for Test 12: [1, 2, 1, 2, 1, 2]
        // Day 0: buy 1
        // Day 1: sell 2 (profit 1)
        // Day 2: cooldown
        // Day 3: buy 1
        // Day 4: sell 2 (profit 1)
        // Day 5: cooldown
        // Total = 1 + 1 = 2!
        testCases[11].expected = 2;

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];

            int resRec = solver.maxProfitRec(tc.prices);
            int resMemo = solver.maxProfitMemo(tc.prices);
            int resTab = solver.maxProfitTabulation(tc.prices);
            int resSpace = solver.maxProfitSpaceOptimized(tc.prices);
            int res2State = solver.maxProfit2StateSkipTabulation(tc.prices);
            int res3Vars = solver.maxProfitThreeVars(tc.prices);

            boolean matchRec = (resRec == tc.expected);
            boolean matchMemo = (resMemo == tc.expected);
            boolean matchTab = (resTab == tc.expected);
            boolean matchSpace = (resSpace == tc.expected);
            boolean match2State = (res2State == tc.expected);
            boolean match3Vars = (res3Vars == tc.expected);

            boolean allPass = matchRec && matchMemo && matchTab && matchSpace && match2State && match3Vars;

            System.out.printf("Test %02d: %-55s | Expected: %-4d | Actual: %-4d | %s\n",
                (i + 1),
                tc.description,
                tc.expected,
                resTab,
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    3-State Rec:       " + resRec + " (" + matchRec + ")");
                System.out.println("    3-State Memo:      " + resMemo + " (" + matchMemo + ")");
                System.out.println("    3-State Tab:       " + resTab + " (" + matchTab + ")");
                System.out.println("    3-State Space-Opt: " + resSpace + " (" + matchSpace + ")");
                System.out.println("    2-State Skip:      " + res2State + " (" + match2State + ")");
                System.out.println("    Forward 3-Vars:    " + res3Vars + " (" + match3Vars + ")");
            } else {
                passedTests++;
            }
        }

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%.1f%%)\n",
            passedTests, totalTests, (passedTests * 100.0) / totalTests);
        System.out.println("----------------------------------------------------------------------------");

        if (passedTests == totalTests) {
            System.out.println(">> ALL TEST CASES PASSED ACROSS ALL 6 IMPLEMENTATIONS (100% PASS)!\n");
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
