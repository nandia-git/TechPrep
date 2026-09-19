package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem05_CountPartitionsWithGivenDifference;

import java.util.*;

/**
 * ============================================================================
 * Problem: Count Partitions with Given Difference (DP-18)
 * Category: Dynamic Programming - Knapsack / Subsets
 * Difficulty: Medium
 * ============================================================================
 *
 * Problem Statement:
 * Given an array 'arr' of non-negative integers and an integer 'd', count the
 * number of ways to partition 'arr' into two subsets, S1 and S2, such that:
 * 1. sum(S1) >= sum(S2)
 * 2. sum(S1) - sum(S2) = d
 *
 * Since the answer may be very large, return it modulo 1,000,000,007 (10^9 + 7).
 *
 * Mathematical Reduction to Subset Sum:
 * Let totalSum = sum(S1) + sum(S2).
 * Given: sum(S1) - sum(S2) = d.
 * Adding the two equations:
 *   2 * sum(S1) = totalSum + d
 *   sum(S1) = (totalSum + d) / 2
 * Alternatively, subtracting the two equations:
 *   2 * sum(S2) = totalSum - d
 *   sum(S2) = (totalSum - d) / 2
 *
 * Feasibility Conditions (When answer is strictly 0):
 * 1. totalSum - d < 0  (totalSum < d): The difference cannot exceed the total sum.
 * 2. (totalSum - d) % 2 != 0: The target subset sum must be an integer.
 *
 * The problem reduces to: Count number of subsets in 'arr' with sum = (totalSum - d) / 2!
 *
 * Note on LeetCode 494 (Target Sum):
 * This problem is mathematically IDENTICAL to LeetCode 494 (Target Sum), where
 * we assign '+' or '-' signs to elements to reach target 'd'.
 * ============================================================================
 */
public class CountPartitionsWithGivenDifference {

    public static final int MOD = 1_000_000_007;

    // ========================================================================
    // Implementation 1: User's Space-Optimized 2-Row Solution
    // Time: O(n * target), Space: O(target)
    // ========================================================================
    public int countPartitionsUser(int[] arr, int d) {
        int totalSum = 0;
        for (int num : arr) totalSum += num;

        // Feasibility check
        if (totalSum < d || (totalSum - d) % 2 != 0) return 0;

        int target = (totalSum - d) / 2;

        int[] dp = new int[target + 1];
        dp[0] = 1;

        if (arr[0] <= target) dp[arr[0]] = (dp[arr[0]] + 1) % MOD;

        for (int i = 1; i < arr.length; i++) {
            int[] curr = new int[target + 1];

            for (int t = 0; t <= target; t++) {
                int notTake = dp[t];
                int take = 0;
                if (arr[i] <= t) {
                    take = dp[t - arr[i]];
                }
                curr[t] = (take + notTake) % MOD;
            }
            dp = curr;
        }

        return dp[target];
    }

    // ========================================================================
    // Implementation 2: Pure Recursion (ind < 0 Base Case)
    // Time: O(2^n), Space: O(n) call stack
    // ========================================================================
    public int countPartitionsRec(int[] arr, int d) {
        int totalSum = 0;
        for (int num : arr) totalSum += num;

        if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
        int target = (totalSum - d) / 2;

        return recHelper(arr.length - 1, target, arr);
    }

    private int recHelper(int ind, int target, int[] arr) {
        if (ind < 0) {
            return (target == 0) ? 1 : 0;
        }

        int notPick = recHelper(ind - 1, target, arr);
        int pick = 0;
        if (arr[ind] <= target) {
            pick = recHelper(ind - 1, target - arr[ind], arr);
        }

        return (notPick + pick) % MOD;
    }

    // ========================================================================
    // Implementation 3: Top-Down Memoization
    // Time: O(n * target), Space: O(n * target) table + O(n) stack
    // ========================================================================
    public int countPartitionsMemo(int[] arr, int d) {
        int totalSum = 0;
        for (int num : arr) totalSum += num;

        if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
        int target = (totalSum - d) / 2;
        int n = arr.length;

        int[][] memo = new int[n][target + 1];
        for (int[] row : memo) Arrays.fill(row, -1);

        return memoHelper(n - 1, target, arr, memo);
    }

    private int memoHelper(int ind, int target, int[] arr, int[][] memo) {
        if (ind == 0) {
            if (target == 0 && arr[0] == 0) return 2;
            if (target == 0 || arr[0] == target) return 1;
            return 0;
        }

        if (memo[ind][target] != -1) return memo[ind][target];

        int notPick = memoHelper(ind - 1, target, arr, memo);
        int pick = (arr[ind] <= target) ? memoHelper(ind - 1, target - arr[ind], arr, memo) : 0;

        return memo[ind][target] = (notPick + pick) % MOD;
    }

    // ========================================================================
    // Implementation 4: Bottom-Up 2D Tabulation
    // Time: O(n * target), Space: O(n * target)
    // ========================================================================
    public int countPartitionsTab(int[] arr, int d) {
        int totalSum = 0;
        for (int num : arr) totalSum += num;

        if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
        int target = (totalSum - d) / 2;
        int n = arr.length;

        int[][] dp = new int[n][target + 1];

        if (arr[0] == 0) {
            dp[0][0] = 2;
        } else {
            dp[0][0] = 1;
            if (arr[0] <= target) dp[0][arr[0]] = 1;
        }

        for (int ind = 1; ind < n; ind++) {
            for (int t = 0; t <= target; t++) {
                int notPick = dp[ind - 1][t];
                int pick = (arr[ind] <= t) ? dp[ind - 1][t - arr[ind]] : 0;
                dp[ind][t] = (notPick + pick) % MOD;
            }
        }

        return dp[n - 1][target];
    }

    // ========================================================================
    // Implementation 5: Single 1D Array Backwards Traversal (Staff / Senior Flex)
    // Time: O(n * target), Space: O(target) - 1 single array!
    // ========================================================================
    public int countPartitions1D(int[] arr, int d) {
        int totalSum = 0;
        for (int num : arr) totalSum += num;

        if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
        int target = (totalSum - d) / 2;

        int[] dp = new int[target + 1];
        dp[0] = 1;

        for (int num : arr) {
            for (int t = target; t >= num; t--) {
                dp[t] = (dp[t] + dp[t - num]) % MOD;
            }
        }

        return dp[target];
    }

    // ========================================================================
    // Implementation 6: Zero-Factoring Math Approach
    // Decouple zeros from DP: run DP on positive elements, then multiply by 2^z
    // ========================================================================
    public int countPartitionsZeroFactoring(int[] arr, int d) {
        int totalSum = 0;
        int zeroCount = 0;
        List<Integer> positives = new ArrayList<>();

        for (int num : arr) {
            totalSum += num;
            if (num == 0) zeroCount++;
            else positives.add(num);
        }

        if (totalSum < d || (totalSum - d) % 2 != 0) return 0;
        int target = (totalSum - d) / 2;

        int[] dp = new int[target + 1];
        dp[0] = 1;

        for (int num : positives) {
            for (int t = target; t >= num; t--) {
                dp[t] = (dp[t] + dp[t - num]) % MOD;
            }
        }

        long ways = dp[target];
        long factor = 1, base = 2;
        int p = zeroCount;
        while (p > 0) {
            if ((p & 1) == 1) factor = (factor * base) % MOD;
            base = (base * base) % MOD;
            p >>= 1;
        }

        return (int) ((ways * factor) % MOD);
    }

    // ========================================================================
    // Visual Trace Demonstration Helper
    // ========================================================================
    public static void countPartitionsWithTrace(int[] arr, int d) {
        int totalSum = 0;
        for (int x : arr) totalSum += x;

        System.out.println("\n  === TRACE: Count Partitions with Given Difference ===");
        System.out.println("  Array: " + Arrays.toString(arr) + " | Difference d: " + d);
        System.out.printf("  Total Sum: %d | (totalSum - d): %d\n", totalSum, (totalSum - d));

        if (totalSum < d || (totalSum - d) % 2 != 0) {
            System.out.println("  --> Impossible partition! (Feasibility check failed). Result: 0");
            return;
        }

        int target = (totalSum - d) / 2;
        System.out.printf("  --> Target S2 = (totalSum - d) / 2 = %d\n", target);

        int[] dp = new int[target + 1];
        dp[0] = 1;
        System.out.printf("  Initial dp: %s\n", Arrays.toString(dp));

        for (int i = 0; i < arr.length; i++) {
            int num = arr[i];
            for (int t = target; t >= num; t--) {
                dp[t] = (dp[t] + dp[t - num]) % MOD;
            }
            System.out.printf("  After item %d (val=%d): %s\n", i, num, Arrays.toString(dp));
        }
        System.out.printf("  --> Total Partitions with Difference %d: %d\n", d, dp[target]);
    }

    // ========================================================================
    // Comprehensive Test Runner (15 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        CountPartitionsWithGivenDifference solver = new CountPartitionsWithGivenDifference();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 05: Count Partitions with Given Difference (DP-18)");
        System.out.println(" Multi-Tier Verification & Mathematical Boundary Audit");
        System.out.println("============================================================================");

        int[][] testArrays = {
            // 1. User example: [1, 2, 3, 4], d = 1 -> totalSum = 10, (10-1)%2 != 0 => 0
            {1, 2, 3, 4},
            // 2. User example modified for even difference: [1, 2, 3, 4], d = 2 -> target = 4 => 2
            {1, 2, 3, 4},
            // 3. Standard GfG example: [5, 2, 6, 4], d = 3 -> totalSum = 17, (17-3)/2 = 7 => 1
            {5, 2, 6, 4},
            // 4. Equal partition (d = 0): [1, 1, 1, 1], d = 0 -> totalSum = 4, target = 2 => 6
            {1, 1, 1, 1},
            // 5. Array with single zero: [0, 1, 2, 3, 4], d = 2 -> 2 * 2^1 = 4
            {0, 1, 2, 3, 4},
            // 6. Array with two zeros: [0, 0, 1, 2, 3, 4], d = 2 -> 2 * 2^2 = 8
            {0, 0, 1, 2, 3, 4},
            // 7. Difference greater than totalSum: [1, 2], d = 5 -> 0
            {1, 2},
            // 8. Odd difference parity: [2, 4], d = 1 -> totalSum = 6, (6-1)=5 odd => 0
            {2, 4},
            // 9. Single element match: [5], d = 5 -> totalSum = 5, target = 0 => 1 ({5} vs {})
            {5},
            // 10. Single element mismatch: [5], d = 3 -> totalSum = 5, (5-3)=2, target = 1 => 0
            {5},
            // 11. All zeros with d = 0: [0, 0], d = 0 -> totalSum = 0, target = 0 => 4
            {0, 0},
            // 12. Larger set: [1, 1, 2, 3], d = 1 -> totalSum = 7, target = 3 => 3
            {1, 1, 2, 3},
            // 13. High difference match: [10, 20, 30], d = 60 -> totalSum = 60, target = 0 => 1
            {10, 20, 30},
            // 14. Complex multi-choice: [1, 2, 3, 1, 2], d = 1 -> totalSum = 9, target = 4 => 5
            {1, 2, 3, 1, 2},
            // 15. Zeros combined with odd parity: [0, 0, 2, 4], d = 1 => 0
            {0, 0, 2, 4}
        };

        int[] diffs = {
            1,   // 1
            2,   // 2
            3,   // 3
            0,   // 4
            2,   // 5
            2,   // 6
            5,   // 7
            1,   // 8
            5,   // 9
            3,   // 10
            0,   // 11
            1,   // 12
            60,  // 13
            1,   // 14
            1    // 15
        };

        int[] expected = {
            0,   // 1
            2,   // 2
            1,   // 3
            6,   // 4
            4,   // 5
            8,   // 6
            0,   // 7
            0,   // 8
            1,   // 9
            0,   // 10
            4,   // 11
            3,   // 12
            1,   // 13
            5,   // 14
            0    // 15
        };

        String[] descriptions = {
            "User Ex 1: [1, 2, 3, 4], d=1 (odd parity)",
            "User Ex 2: [1, 2, 3, 4], d=2 (even parity)",
            "GfG Ex: [5, 2, 6, 4], d=3",
            "Equal Partition d=0: [1, 1, 1, 1]",
            "Single zero [0, 1, 2, 3, 4], d=2",
            "Two zeros [0, 0, 1, 2, 3, 4], d=2",
            "d > totalSum [1, 2], d=5",
            "Odd parity [2, 4], d=1",
            "Single element match [5], d=5",
            "Single element mismatch [5], d=3",
            "All zeros [0, 0], d=0",
            "Multi-subset [1, 1, 2, 3], d=1",
            "High diff match [10, 20, 30], d=60",
            "Complex mix [1, 2, 3, 1, 2], d=1",
            "Zeros + odd parity [0, 0, 2, 4], d=1"
        };

        for (int t = 0; t < testArrays.length; t++) {
            total++;
            int[] arr = testArrays[t];
            int d = diffs[t];
            int exp = expected[t];

            int resUser = solver.countPartitionsUser(arr, d);
            int resRec  = solver.countPartitionsRec(arr, d);
            int resMemo = solver.countPartitionsMemo(arr, d);
            int resTab  = solver.countPartitionsTab(arr, d);
            int res1D   = solver.countPartitions1D(arr, d);
            int resZero = solver.countPartitionsZeroFactoring(arr, d);

            boolean allMatch = (resUser == exp) && (resRec == exp) && (resMemo == exp)
                    && (resTab == exp) && (res1D == exp) && (resZero == exp);

            if (allMatch) {
                passed++;
                System.out.printf("Test %2d: %-38s | Expected: %4d -> [PASS]\n",
                        (t + 1), descriptions[t], exp);
                System.out.printf("         User: %4d | Rec: %4d | Memo: %4d | Tab: %4d | 1D: %4d | ZeroFact: %4d\n",
                        resUser, resRec, resMemo, resTab, res1D, resZero);
            } else {
                System.out.printf("Test %2d: %-38s | Expected: %4d -> [FAIL]\n",
                        (t + 1), descriptions[t], exp);
                System.out.printf("         User: %4d | Rec: %4d | Memo: %4d | Tab: %4d | 1D: %4d | ZeroFact: %4d\n",
                        resUser, resRec, resMemo, resTab, res1D, resZero);
            }
        }

        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (Test Case 2: [1, 2, 3, 4], d = 2)");
        System.out.println("============================================================================");
        countPartitionsWithTrace(testArrays[1], diffs[1]);

        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)\n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
