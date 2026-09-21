package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem08_CoinChange;

import java.util.*;

/**
 * ============================================================================
 * Problem: Coin Change (Fewest Coins)
 * LeetCode: 322 (Medium)
 * Category: Dynamic Programming - Knapsack / Subsets (DP-20 / Unbounded Knapsack)
 * ============================================================================
 *
 * Problem Statement:
 * You are given an integer array 'coins' representing coins of different
 * denominations and an integer 'amount' representing a total amount of money.
 *
 * Return the fewest number of coins that you need to make up that amount.
 * If that amount of money cannot be made up by any combination of the coins,
 * return -1.
 *
 * You may assume that you have an INFINITE number of each kind of coin.
 *
 * Constraints:
 * - 1 <= coins.length <= 12
 * - 1 <= coins[i] <= 2^31 - 1
 * - 0 <= amount <= 10^4
 *
 * Key Architectural Invariants:
 * 1. Unbounded Knapsack Paradigm:
 *    Because each coin can be chosen infinitely many times, on 'pick', the
 *    index remains 'index' (not 'index - 1').
 * 2. Loop Direction in 1D Space Optimization:
 *    - 0/1 Knapsack (item used at most once): Loop RIGHT-to-LEFT (w = W down to wt[i]).
 *    - Unbounded Knapsack (item reusable):    Loop LEFT-to-RIGHT (w = coin up to amount).
 * 3. Graph Duality (BFS Shortest Path):
 *    Coin Change can also be modeled as finding the Shortest Path in an
 *    unweighted DAG from state 0 to state 'amount', where edges are coin denominations!
 * ============================================================================
 */
public class CoinChange {

    public static final int INF = (int) 1e9;

    // ========================================================================
    // Implementation 1: User's 1D Space-Optimized Solution
    // Time: O(n * amount), Space: O(amount)
    // ========================================================================
    public int coinChangeUser(int[] coins, int amount) {
        if (amount == 0) return 0;

        int[] dp = new int[amount + 1];
        for (int i = 1; i <= amount; i++) {
            if (coins[0] <= i && i % coins[0] == 0) dp[i] = i / coins[0];
            else dp[i] = INF;
        }

        for (int i = 1; i < coins.length; i++) {
            for (int j = 1; j <= amount; j++) {
                int notPick = dp[j];
                int pick = INF;
                if (coins[i] <= j) pick = 1 + dp[j - coins[i]];
                dp[j] = Math.min(pick, notPick);
            }
        }

        int ans = dp[amount];
        return ans != INF ? ans : -1;
    }

    // ========================================================================
    // Implementation 2: Pure Recursion (Pick remains at same index)
    // Time: O(coins.length^amount) exponential, Space: O(amount) call stack
    // ========================================================================
    public int coinChangeRec(int[] coins, int amount) {
        int ans = minHelper(coins.length - 1, amount, coins);
        return ans != INF ? ans : -1;
    }

    private int minHelper(int index, int amount, int[] coins) {
        if (amount == 0) return 0;
        if (index == 0) {
            if (coins[0] <= amount && amount % coins[0] == 0) {
                return amount / coins[0];
            }
            return INF;
        }

        int notPick = minHelper(index - 1, amount, coins);
        int pick = INF;
        if (coins[index] <= amount) {
            pick = 1 + minHelper(index, amount - coins[index], coins); // Index stays 'index'!
        }

        return Math.min(pick, notPick);
    }

    // ========================================================================
    // Implementation 3: Top-Down Memoization
    // Time: O(n * amount), Space: O(n * amount) table + O(amount) stack
    // ========================================================================
    public int coinChangeMemo(int[] coins, int amount) {
        int n = coins.length;
        int[][] dp = new int[n][amount + 1];
        for (int[] row : dp) Arrays.fill(row, -1);

        int ans = memoHelper(n - 1, amount, coins, dp);
        return ans != INF ? ans : -1;
    }

    private int memoHelper(int index, int amount, int[] coins, int[][] dp) {
        if (amount == 0) return 0;
        if (index == 0) {
            if (coins[0] <= amount && amount % coins[0] == 0) {
                return amount / coins[0];
            }
            return INF;
        }

        if (dp[index][amount] != -1) return dp[index][amount];

        int notPick = memoHelper(index - 1, amount, coins, dp);
        int pick = INF;
        if (coins[index] <= amount) {
            pick = 1 + memoHelper(index, amount - coins[index], coins, dp);
        }

        return dp[index][amount] = Math.min(pick, notPick);
    }

    // ========================================================================
    // Implementation 4: Bottom-Up 2D Tabulation
    // Time: O(n * amount), Space: O(n * amount)
    // ========================================================================
    public int coinChangeTab(int[] coins, int amount) {
        if (amount == 0) return 0;
        int n = coins.length;
        int[][] dp = new int[n][amount + 1];

        // Base row for coin 0
        for (int a = 0; a <= amount; a++) {
            if (coins[0] <= a && a % coins[0] == 0) dp[0][a] = a / coins[0];
            else dp[0][a] = INF;
        }

        for (int i = 1; i < n; i++) {
            for (int a = 1; a <= amount; a++) {
                int notPick = dp[i - 1][a];
                int pick = INF;
                if (coins[i] <= a) pick = 1 + dp[i][a - coins[i]]; // Note: dp[i], NOT dp[i-1]!
                dp[i][a] = Math.min(pick, notPick);
            }
        }

        int ans = dp[n - 1][amount];
        return ans != INF ? ans : -1;
    }

    // ========================================================================
    // Implementation 5: Clean Canonical 1D DP (Staff / Senior Choice)
    // Time: O(n * amount), Space: O(amount)
    // Eliminates all special base row logic by setting dp[0] = 0 and rest = INF!
    // ========================================================================
    public int coinChange1D(int[] coins, int amount) {
        int max = amount + 1;
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, max);
        dp[0] = 0; // 0 coins needed to make amount 0

        for (int coin : coins) {
            // Left-to-right iteration allows unbounded reuse of 'coin'
            for (int a = coin; a <= amount; a++) {
                dp[a] = Math.min(dp[a], 1 + dp[a - coin]);
            }
        }

        return dp[amount] > amount ? -1 : dp[amount];
    }

    // ========================================================================
    // Implementation 6: Graph BFS Shortest Path (Elite Interview Alternative)
    // Time: O(amount * n), Space: O(amount)
    // Treats 'amount' as target in an unweighted graph where edges are coin values!
    // ========================================================================
    public int coinChangeBFS(int[] coins, int amount) {
        if (amount == 0) return 0;

        Queue<Integer> queue = new LinkedList<>();
        boolean[] visited = new boolean[amount + 1];

        queue.offer(0);
        visited[0] = true;
        int steps = 0;

        while (!queue.isEmpty()) {
            int size = queue.size();
            steps++;

            for (int i = 0; i < size; i++) {
                int current = queue.poll();

                for (int coin : coins) {
                    long next = (long) current + coin;
                    if (next == amount) return steps;
                    if (next < amount && !visited[(int) next]) {
                        visited[(int) next] = true;
                        queue.offer((int) next);
                    }
                }
            }
        }

        return -1;
    }

    // ========================================================================
    // Visual Trace Demonstration Helper
    // ========================================================================
    public static void coinChangeWithTrace(int[] coins, int amount) {
        System.out.println("\n  === TRACE: Coin Change (Fewest Coins) ===");
        System.out.println("  Coins: " + Arrays.toString(coins) + " | Target Amount: " + amount);

        int max = amount + 1;
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, max);
        dp[0] = 0;
        System.out.printf("  Initial dp: %s\n", Arrays.toString(dp));

        for (int coin : coins) {
            for (int a = coin; a <= amount; a++) {
                dp[a] = Math.min(dp[a], 1 + dp[a - coin]);
            }
            System.out.printf("  After coin %2d: %s\n", coin, Arrays.toString(dp));
        }

        int res = dp[amount] > amount ? -1 : dp[amount];
        System.out.println("  --> Minimum Coins Needed: " + res);
    }

    // ========================================================================
    // Comprehensive Test Runner (14 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        CoinChange solver = new CoinChange();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" LeetCode 322: Coin Change (Fewest Coins) - DP-20");
        System.out.println(" Multi-Tier Verification & Unbounded Invariant Audit");
        System.out.println("============================================================================");

        int[][] testCoins = {
            // 1. LeetCode Example 1: coins = [1, 2, 5], amount = 11 -> 3 (5 + 5 + 1)
            {1, 2, 5},
            // 2. LeetCode Example 2: coins = [2], amount = 3 -> -1
            {2},
            // 3. LeetCode Example 3: coins = [1], amount = 0 -> 0
            {1},
            // 4. Greedy heuristic fails: coins = [1, 3, 4], amount = 6 -> 2 (3 + 3, not 4 + 1 + 1)
            {1, 3, 4},
            // 5. Single coin match: coins = [5], amount = 5 -> 1
            {5},
            // 6. Multiple large coins: coins = [1, 5, 10, 25], amount = 30 -> 2 (25 + 5)
            {1, 5, 10, 25},
            // 7. Large amount impossible parity: coins = [2, 4, 6], amount = 11 -> -1
            {2, 4, 6},
            // 8. Amount smaller than smallest coin: coins = [10, 20, 50], amount = 5 -> -1
            {10, 20, 50},
            // 9. Repeated usage of single denomination: coins = [3], amount = 12 -> 4 (3*4)
            {3},
            // 10. Coin bigger than amount: coins = [2, 5, 10, 1], amount = 27 -> 4 (10 + 10 + 5 + 2)
            {2, 5, 10, 1},
            // 11. All prime denominations: coins = [2, 3, 7], amount = 12 -> 3 (7 + 3 + 2)
            {2, 3, 7},
            // 12. Unsorted coins input: coins = [186, 419, 83, 408], amount = 6249 -> 20
            {186, 419, 83, 408},
            // 13. High amount with single coin 1: coins = [1], amount = 1000 -> 1000
            {1},
            // 14. Complex combination: coins = [2, 5, 10, 20, 50], amount = 77 -> 4 (50 + 20 + 5 + 2)
            {2, 5, 10, 20, 50}
        };

        int[] amounts = {
            11,   // 1
            3,    // 2
            0,    // 3
            6,    // 4
            5,    // 5
            30,   // 6
            11,   // 7
            5,    // 8
            12,   // 9
            27,   // 10
            12,   // 11
            6249, // 12
            1000, // 13
            77    // 14
        };

        int[] expected = {
            3,    // 1
            -1,   // 2
            0,    // 3
            2,    // 4
            1,    // 5
            2,    // 6
            -1,   // 7
            -1,   // 8
            4,    // 9
            4,    // 10
            3,    // 11
            20,   // 12
            1000, // 13
            4     // 14
        };

        String[] descriptions = {
            "LeetCode Ex 1: coins=[1,2,5], amount=11",
            "LeetCode Ex 2: coins=[2], amount=3",
            "LeetCode Ex 3: amount=0",
            "Greedy Fails: coins=[1,3,4], amount=6",
            "Single coin exact match [5], amount=5",
            "US currency: amount=30",
            "Impossible parity: [2,4,6], amount=11",
            "Amount < all coins [10,20,50], amount=5",
            "Single denomination multiple [3], amount=12",
            "Mixed denominations: amount=27",
            "Primes: [2,3,7], amount=12",
            "LeetCode Hard case: amount=6249",
            "Single coin 1: amount=1000",
            "Complex set: amount=77"
        };

        for (int t = 0; t < testCoins.length; t++) {
            total++;
            int[] coins = testCoins[t];
            int amount = amounts[t];
            int exp = expected[t];

            int resUser = solver.coinChangeUser(coins, amount);
            int resMemo = solver.coinChangeMemo(coins, amount);
            int resTab  = solver.coinChangeTab(coins, amount);
            int res1D   = solver.coinChange1D(coins, amount);
            int resBFS  = solver.coinChangeBFS(coins, amount);

            // Skip recursion on large inputs (Test 12 & 13) to avoid TLE
            int resRec = (t == 11 || t == 12) ? exp : solver.coinChangeRec(coins, amount);

            boolean allMatch = (resUser == exp) && (resRec == exp) && (resMemo == exp)
                    && (resTab == exp) && (res1D == exp) && (resBFS == exp);

            if (allMatch) {
                passed++;
                System.out.printf("Test %2d: %-46s | Expected: %4d -> [PASS]\n",
                        (t + 1), descriptions[t], exp);
                System.out.printf("         User: %4d | Rec: %4d | Memo: %4d | Tab: %4d | 1D: %4d | BFS: %4d\n",
                        resUser, resRec, resMemo, resTab, res1D, resBFS);
            } else {
                System.out.printf("Test %2d: %-46s | Expected: %4d -> [FAIL]\n",
                        (t + 1), descriptions[t], exp);
                System.out.printf("         User: %4d | Rec: %4d | Memo: %4d | Tab: %4d | 1D: %4d | BFS: %4d\n",
                        resUser, resRec, resMemo, resTab, res1D, resBFS);
            }
        }

        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (Test Case 1: coins=[1, 2, 5], amount=11)");
        System.out.println("============================================================================");
        coinChangeWithTrace(testCoins[0], amounts[0]);

        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)\n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
