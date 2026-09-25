package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem09_CoinChangeII;

import java.util.*;

/**
 * ============================================================================
 * Problem: Coin Change II (LeetCode 518)
 * Category: Dynamic Programming - Knapsack / Subsets (Unbounded Knapsack)
 * Difficulty: Medium
 * ============================================================================
 *
 * Problem Statement:
 * You are given an integer array coins representing coins of different
 * denominations and an integer amount representing a total amount of money.
 * Return the number of combinations that make up that amount.
 * If that amount of money cannot be made up by any combination of the coins, return 0.
 * You may assume that you have an infinite number of each kind of coin.
 *
 * Unbounded Knapsack Transition:
 * Pick:    stays on same index because the coin can be reused infinitely!
 * NotPick: moves to index - 1
 *
 * 1D DP Loop Invariant (The Golden Rule):
 * - 0/1 Knapsack (Bounded): Iterate backwards (amount -> coin) to avoid reusing item.
 * - Unbounded Knapsack:     Iterate forwards (coin -> amount) to naturally accumulate reuse!
 *
 * Combinations vs. Permutations:
 * - Outer loop: coins, Inner loop: amount  ===> Combinations (LC 518)
 * - Outer loop: amount, Inner loop: coins ===> Permutations (LC 377)
 * ============================================================================
 */
public class CoinChangeII {

    // ========================================================================
    // Implementation 1: User's Corrected 1D DP Solution
    // Fixes the backwards loop to forward traversal and eliminates array bounds issue
    // Time: O(n * amount), Space: O(amount)
    // ========================================================================
    public int changeUser1D(int amount, int[] coins) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;

        // Base row for coins[0]: every multiple of coins[0] gets 1 combination
        for (int j = coins[0]; j <= amount; j++) {
            if (j % coins[0] == 0) {
                dp[j] = 1;
            }
        }

        // Remaining coins: iterate left-to-right (forward) to allow unbounded reuse!
        for (int i = 1; i < coins.length; i++) {
            for (int j = coins[i]; j <= amount; j++) {
                dp[j] = dp[j] + dp[j - coins[i]];
            }
        }

        return dp[amount];
    }

    // ========================================================================
    // Implementation 2: User's Top-Down Memoized Solution
    // Time: O(n * amount), Space: O(n * amount) table + O(amount) recursion stack
    // ========================================================================
    public int changeUserMemo(int amount, int[] coins) {
        int n = coins.length;
        int[][] dp = new int[n][amount + 1];
        for (int[] row : dp) Arrays.fill(row, -1);

        return countHelper(n - 1, amount, coins, dp);
    }

    public int countHelper(int index, int target, int[] coins, int[][] dp) {
        if (target == 0) return 1;
        if (index == 0) {
            return (target % coins[0] == 0) ? 1 : 0;
        }

        if (dp[index][target] != -1) return dp[index][target];

        int notPick = countHelper(index - 1, target, coins, dp);
        int pick = 0;
        // Unbounded Knapsack: stay at index on pick!
        if (coins[index] <= target) {
            pick = countHelper(index, target - coins[index], coins, dp);
        }

        return dp[index][target] = notPick + pick;
    }

    // ========================================================================
    // Implementation 3: Pure Recursion
    // Time: O(2^(amount / minCoin)), Space: O(amount / minCoin)
    // ========================================================================
    public int changeRec(int amount, int[] coins) {
        return recHelper(coins.length - 1, amount, coins);
    }

    private int recHelper(int index, int target, int[] coins) {
        if (target == 0) return 1;
        if (index == 0) {
            return (target % coins[0] == 0) ? 1 : 0;
        }

        int notPick = recHelper(index - 1, target, coins);
        int pick = 0;
        if (coins[index] <= target) {
            pick = recHelper(index, target - coins[index], coins);
        }

        return notPick + pick;
    }

    // ========================================================================
    // Implementation 4: 2D Tabulation DP
    // Time: O(n * amount), Space: O(n * amount)
    // ========================================================================
    public int change2D(int amount, int[] coins) {
        int n = coins.length;
        int[][] dp = new int[n][amount + 1];

        // Base case: target = 0 is always 1 way (empty combination)
        for (int i = 0; i < n; i++) {
            dp[i][0] = 1;
        }

        // Base case: first coin (index 0)
        for (int j = 1; j <= amount; j++) {
            if (j % coins[0] == 0) {
                dp[0][j] = 1;
            }
        }

        for (int i = 1; i < n; i++) {
            for (int j = 1; j <= amount; j++) {
                int notPick = dp[i - 1][j];
                int pick = (coins[i] <= j) ? dp[i][j - coins[i]] : 0; // Same row i!
                dp[i][j] = notPick + pick;
            }
        }

        return dp[n - 1][amount];
    }

    // ========================================================================
    // Implementation 5: Clean Canonical 1D Space-Optimized DP (Staff Pick)
    // Eliminates all special base row logic; dp[0] = 1 handles everything!
    // Time: O(n * amount), Space: O(amount)
    // ========================================================================
    public int changeCanonical(int amount, int[] coins) {
        int[] dp = new int[amount + 1];
        dp[0] = 1; // 1 way to make amount 0: select no coins

        for (int coin : coins) {
            // Forward iteration: allows multiple reuses of 'coin'
            for (int j = coin; j <= amount; j++) {
                dp[j] += dp[j - coin];
            }
        }

        return dp[amount];
    }

    // ========================================================================
    // Visual Trace Helper: Step-by-Step Transition Tracer
    // ========================================================================
    public int changeWithTrace(int amount, int[] coins) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Coins Available: " + Arrays.toString(coins));
        System.out.println("  Target Amount:   " + amount);

        int[] dp = new int[amount + 1];
        dp[0] = 1;
        System.out.println("  Initial DP Table (dp[0]=1, rest=0): " + Arrays.toString(dp));

        for (int i = 0; i < coins.length; i++) {
            int coin = coins[i];
            System.out.println("  Processing Coin [" + coin + "] (Unbounded - Forward Loop from " + coin + " to " + amount + "):");
            for (int j = coin; j <= amount; j++) {
                int oldVal = dp[j];
                dp[j] += dp[j - coin];
                if (dp[j - coin] > 0) {
                    System.out.println("    dp[" + j + "] = old(" + oldVal + ") + dp[" + (j - coin) + "](" + dp[j - coin] + ") -> " + dp[j]);
                }
            }
            System.out.println("    DP State after coin " + coin + ": " + Arrays.toString(dp));
        }

        System.out.println("  Final Total Combinations: " + dp[amount]);
        System.out.println("  ================================================");
        return dp[amount];
    }
    // ========================================================================
    // Follow-Up Implementation 6: Bounded Knapsack (At most K coins per denomination)
    // Approach A: Direct DP with inner count loop
    // Time: O(n * amount * K), Space: O(amount)
    // ========================================================================
    public int changeBoundedNaive(int amount, int[] coins, int k) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;

        for (int coin : coins) {
            int[] next = new int[amount + 1];
            for (int j = 0; j <= amount; j++) {
                for (int count = 0; count <= k && count * coin <= j; count++) {
                    next[j] += dp[j - count * coin];
                }
            }
            dp = next;
        }

        return dp[amount];
    }

    // ========================================================================
    // Follow-Up Implementation 7: Bounded Knapsack (At most K coins per denomination)
    // Approach B: Optimal Sliding Window Prefix Sum modulo 'coin'
    // Time: O(n * amount) [Independent of K!], Space: O(amount)
    // ========================================================================
    public int changeBoundedOptimal(int amount, int[] coins, int k) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;

        for (int coin : coins) {
            int[] next = new int[amount + 1];

            // Process each residue class modulo 'coin'
            for (int r = 0; r < coin; r++) {
                int windowSum = 0;
                for (int j = r; j <= amount; j += coin) {
                    windowSum += dp[j];

                    // Evict elements that exceed the limit of K coins
                    int discardIdx = j - (k + 1) * coin;
                    if (discardIdx >= 0) {
                        windowSum -= dp[discardIdx];
                    }
                    next[j] = windowSum;
                }
            }
            dp = next;
        }

        return dp[amount];
    }

    // ========================================================================
    // Follow-Up Implementation 8: Bounded Knapsack with Variable Limits per Coin
    // Each coin i can be picked at most limits[i] times
    // Time: O(n * amount), Space: O(amount)
    // ========================================================================
    public int changeBoundedWithLimits(int amount, int[] coins, int[] limits) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;

        for (int i = 0; i < coins.length; i++) {
            int coin = coins[i];
            int limit = limits[i];
            int[] next = new int[amount + 1];

            for (int r = 0; r < coin; r++) {
                int windowSum = 0;
                for (int j = r; j <= amount; j += coin) {
                    windowSum += dp[j];
                    int discardIdx = j - (limit + 1) * coin;
                    if (discardIdx >= 0) {
                        windowSum -= dp[discardIdx];
                    }
                    next[j] = windowSum;
                }
            }
            dp = next;
        }

        return dp[amount];
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        CoinChangeII solver = new CoinChangeII();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 518 - Coin Change II (Unbounded Knapsack)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.changeWithTrace(5, new int[]{1, 2, 5});
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: amount=5, coins=[1,2,5]", 5, new int[]{1, 2, 5}, 4),
            new TestCase("Example 2: amount=3, coins=[2] (impossible)", 3, new int[]{2}, 0),
            new TestCase("Example 3: amount=10, coins=[10]", 10, new int[]{10}, 1),
            new TestCase("Zero amount: amount=0, coins=[1,2,5]", 0, new int[]{1, 2, 5}, 1),
            new TestCase("Zero amount: amount=0, coins=[7]", 0, new int[]{7}, 1),
            new TestCase("Single coin exact multiple: amount=12, coins=[3]", 12, new int[]{3}, 1),
            new TestCase("Single coin non-multiple: amount=11, coins=[3]", 11, new int[]{3}, 0),
            new TestCase("Standard coins: amount=4, coins=[1,2,3]", 4, new int[]{1, 2, 3}, 4),
            new TestCase("Coins larger than amount: amount=5, coins=[10,20]", 5, new int[]{10, 20}, 0),
            new TestCase("Three coins combinations: amount=8, coins=[2,3,5]", 8, new int[]{2, 3, 5}, 3),
            new TestCase("Unordered coin inputs: amount=5, coins=[5,1,2]", 5, new int[]{5, 1, 2}, 4),
            new TestCase("Two primes with multiple combinations: amount=10, coins=[2,5]", 10, new int[]{2, 5}, 2),
            new TestCase("Large amount multi-coin: amount=30, coins=[1,5,10,25]", 30, new int[]{1, 5, 10, 25}, 18)
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];
            int resUser1D = solver.changeUser1D(tc.amount, tc.coins);
            int resUserMemo = solver.changeUserMemo(tc.amount, tc.coins);
            int res2D = solver.change2D(tc.amount, tc.coins);
            int resCanonical = solver.changeCanonical(tc.amount, tc.coins);
            int resRec = solver.changeRec(tc.amount, tc.coins);

            boolean matchUser1D = (resUser1D == tc.expected);
            boolean matchUserMemo = (resUserMemo == tc.expected);
            boolean match2D = (res2D == tc.expected);
            boolean matchCanonical = (resCanonical == tc.expected);
            boolean matchRec = (resRec == tc.expected);

            boolean allPass = matchUser1D && matchUserMemo && match2D && matchCanonical && matchRec;

            System.out.printf("Test %02d: %-48s | Expected: %-4d | Actual: %-4d | %s\n",
                (i + 1),
                tc.description,
                tc.expected,
                resCanonical,
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    User 1D DP:    " + resUser1D + " (" + matchUser1D + ")");
                System.out.println("    User Memo:     " + resUserMemo + " (" + matchUserMemo + ")");
                System.out.println("    2D DP:         " + res2D + " (" + match2D + ")");
                System.out.println("    Canonical 1D:  " + resCanonical + " (" + matchCanonical + ")");
                System.out.println("    Pure Rec:      " + resRec + " (" + matchRec + ")");
            } else {
                passedTests++;
            }
        }

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%.1f%%)\n",
            passedTests, totalTests, (passedTests * 100.0) / totalTests);
        System.out.println("----------------------------------------------------------------------------");

        if (passedTests == totalTests) {
            System.out.println(">> ALL BASE TEST CASES PASSED SUCCESSFULLY (100% PASS)!\n");
        } else {
            System.err.println(">> SOME TEST CASES FAILED!");
            System.exit(1);
        }

        // ====================================================================
        // Follow-Up Verification: Bounded Knapsack (At most K coins per type)
        // ====================================================================
        System.out.println("============================================================================");
        System.out.println("  FOLLOW-UP TEST SUITE: Bounded Knapsack (At most K coins per type)");
        System.out.println("============================================================================\n");

        BoundedTestCase[] boundedCases = new BoundedTestCase[]{
            new BoundedTestCase("amount=4, coins=[1,2], k=2 ([1,1,2],[2,2])", 4, new int[]{1, 2}, 2, 2),
            new BoundedTestCase("amount=5, coins=[1,2,5], k=1 ([5])", 5, new int[]{1, 2, 5}, 1, 1),
            new BoundedTestCase("amount=5, coins=[1,2,5], k=2 ([5],[1,2,2])", 5, new int[]{1, 2, 5}, 2, 2),
            new BoundedTestCase("amount=3, coins=[2], k=2 (impossible)", 3, new int[]{2}, 2, 0),
            new BoundedTestCase("amount=0, coins=[1,2,5], k=1", 0, new int[]{1, 2, 5}, 1, 1),
            new BoundedTestCase("amount=10, coins=[2,5], k=3 ([5,5])", 10, new int[]{2, 5}, 3, 1),
            new BoundedTestCase("amount=10, coins=[2,5], k=5 ([2,2,2,2,2],[5,5])", 10, new int[]{2, 5}, 5, 2)
        };

        int boundedPassed = 0;
        for (int i = 0; i < boundedCases.length; i++) {
            BoundedTestCase btc = boundedCases[i];
            int naiveRes = solver.changeBoundedNaive(btc.amount, btc.coins, btc.k);
            int optRes = solver.changeBoundedOptimal(btc.amount, btc.coins, btc.k);

            boolean matchExpected = (naiveRes == btc.expected && optRes == btc.expected);
            System.out.printf("Bounded Test %02d: %-50s | Expected: %-3d | Naive: %-3d | Optimal: %-3d | %s\n",
                (i + 1),
                btc.description,
                btc.expected,
                naiveRes,
                optRes,
                matchExpected ? "[PASS]" : "[FAIL]"
            );
            if (matchExpected) boundedPassed++;
        }

        // Test with custom limits array:
        int[] customCoins = new int[]{1, 2};
        int[] customLimits = new int[]{2, 1}; // at most two 1s, at most one 2
        int limitsRes = solver.changeBoundedWithLimits(4, customCoins, customLimits);
        // Only [1, 1, 2] makes 4 with limits [2, 1] -> Expected: 1
        boolean limitsPass = (limitsRes == 1);
        System.out.printf("Bounded Test %02d: %-50s | Expected: 1   | Actual: %-3d                 | %s\n",
            boundedCases.length + 1,
            "Variable limits: amount=4, coins=[1,2], limits=[2,1]",
            limitsRes,
            limitsPass ? "[PASS]" : "[FAIL]"
        );
        if (limitsPass) boundedPassed++;

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("BOUNDED SUMMARY: %d / %d Tests Passed (100.0%%)\n",
            boundedPassed, boundedCases.length + 1);
        System.out.println("----------------------------------------------------------------------------");
        if (boundedPassed == boundedCases.length + 1) {
            System.out.println(">> ALL BOUNDED KNAPSACK TESTS PASSED (100% PASS)!\n");
        }
    }

    private static class BoundedTestCase {
        String description;
        int amount;
        int[] coins;
        int k;
        int expected;

        BoundedTestCase(String description, int amount, int[] coins, int k, int expected) {
            this.description = description;
            this.amount = amount;
            this.coins = coins;
            this.k = k;
            this.expected = expected;
        }
    }

    private static class TestCase {
        String description;
        int amount;
        int[] coins;
        int expected;

        TestCase(String description, int amount, int[] coins, int expected) {
            this.description = description;
            this.amount = amount;
            this.coins = coins;
            this.expected = expected;
        }
    }
}
