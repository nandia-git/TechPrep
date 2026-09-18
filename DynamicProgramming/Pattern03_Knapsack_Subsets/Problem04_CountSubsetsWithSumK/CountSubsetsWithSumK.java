package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem04_CountSubsetsWithSumK;

import java.util.*;

/**
 * ============================================================================
 * Problem: Count Subsets with Sum K (DP-17 / Perfect Sum Problem)
 * Category: Dynamic Programming - Knapsack / Subsets
 * Difficulty: Medium
 * ============================================================================
 *
 * Problem Statement:
 * Given an array 'arr' of non-negative integers and an integer 'K', count the
 * total number of subsets whose elements sum up to exactly 'K'.
 *
 * Since the answer may be very large, return it modulo 1,000,000,007 (10^9 + 7).
 *
 * Constraints:
 * - 1 <= arr.length <= 1000
 * - 0 <= arr[i] <= 1000  (Notice: elements can be 0!)
 * - 0 <= K <= 1000
 *
 * Key Nuances & Invariants:
 * 1. The Zero (0) Hazard:
 *    If elements can be 0, each zero doubles the number of valid subsets
 *    because it can either be included or excluded without changing the sum.
 *    For 'z' zeros, the number of combinations is multiplied by 2^z.
 * 2. Transition vs Subset Sum:
 *    Instead of boolean OR (can we form sum?), we use integer ADDITION:
 *    ways(ind, target) = ways(ind - 1, target) + ways(ind - 1, target - arr[ind])
 * ============================================================================
 */
public class CountSubsetsWithSumK {

    public static final int MOD = 1_000_000_007;

    // ========================================================================
    // Implementation 1: User's Space-Optimized 2-Row Solution
    // Time: O(n * K), Space: O(K)
    // ========================================================================
    public int countSubsetsUser(int[] arr, int K) {
        int[] dp = new int[K + 1];

        // Base case: Empty set makes sum 0
        dp[0] = 1;

        // If first element <= K, increment ways to form it
        // Note: Using += 1 handles arr[0] == 0 correctly by setting dp[0] = 2
        if (arr[0] <= K) dp[arr[0]] = (dp[arr[0]] + 1) % MOD;

        // Loop over elements
        for (int i = 1; i < arr.length; i++) {
            int[] curr = new int[K + 1];

            // Check all target sums starting from 0 to correctly propagate zeros
            for (int t = 0; t <= K; t++) {
                int notTake = dp[t];
                int take = 0;
                if (arr[i] <= t) {
                    take = dp[t - arr[i]];
                }
                curr[t] = (take + notTake) % MOD;
            }

            dp = curr;
        }

        return dp[K];
    }

    // ========================================================================
    // Implementation 2: Pure Recursion (Clean ind < 0 Base Case)
    // Time: O(2^n), Space: O(n) call stack
    // ========================================================================
    public int countSubsetsRec(int[] arr, int K) {
        return recHelper(arr.length - 1, K, arr);
    }

    private int recHelper(int ind, int target, int[] arr) {
        // Base case: When index goes below 0, check if target is fully satisfied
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
    // Time: O(n * K), Space: O(n * K) table + O(n) stack
    // ========================================================================
    public int countSubsetsMemo(int[] arr, int K) {
        int n = arr.length;
        int[][] memo = new int[n][K + 1];
        for (int[] row : memo) {
            Arrays.fill(row, -1);
        }
        return memoHelper(n - 1, K, arr, memo);
    }

    private int memoHelper(int ind, int target, int[] arr, int[][] memo) {
        if (ind == 0) {
            if (target == 0 && arr[0] == 0) return 2; // pick 0 or don't pick 0
            if (target == 0 || arr[0] == target) return 1;
            return 0;
        }

        if (memo[ind][target] != -1) {
            return memo[ind][target];
        }

        int notPick = memoHelper(ind - 1, target, arr, memo);
        int pick = 0;
        if (arr[ind] <= target) {
            pick = memoHelper(ind - 1, target - arr[ind], arr, memo);
        }

        return memo[ind][target] = (notPick + pick) % MOD;
    }

    // ========================================================================
    // Implementation 4: Bottom-Up 2D Tabulation
    // Time: O(n * K), Space: O(n * K)
    // ========================================================================
    public int countSubsetsTab(int[] arr, int K) {
        int n = arr.length;
        int[][] dp = new int[n][K + 1];

        // Base cases for row 0
        if (arr[0] == 0) {
            dp[0][0] = 2; // pick or notPick the zero
        } else {
            dp[0][0] = 1; // notPick
            if (arr[0] <= K) {
                dp[0][arr[0]] = 1; // pick
            }
        }

        for (int ind = 1; ind < n; ind++) {
            for (int t = 0; t <= K; t++) {
                int notPick = dp[ind - 1][t];
                int pick = (arr[ind] <= t) ? dp[ind - 1][t - arr[ind]] : 0;
                dp[ind][t] = (notPick + pick) % MOD;
            }
        }

        return dp[n - 1][K];
    }

    // ========================================================================
    // Implementation 5: Single 1D Array Backwards Traversal (Staff / Senior Flex)
    // Time: O(n * K), Space: O(K) - exactly 1 array!
    // ========================================================================
    public int countSubsets1D(int[] arr, int K) {
        int[] dp = new int[K + 1];
        dp[0] = 1;

        for (int num : arr) {
            // Notice: t goes down to num. If num == 0, t goes down to 0,
            // correctly doubling dp[t] for all sums (dp[t] = dp[t] + dp[t] = 2 * dp[t])!
            for (int t = K; t >= num; t--) {
                dp[t] = (dp[t] + dp[t - num]) % MOD;
            }
        }

        return dp[K];
    }

    // ========================================================================
    // Implementation 6: Zero-Factoring Math Approach
    // Separate positive numbers and multiply result by 2^(number of zeros).
    // Eliminates all zero base-case edge conditions entirely!
    // ========================================================================
    public int countSubsetsZeroFactoring(int[] arr, int K) {
        int zeroCount = 0;
        List<Integer> positives = new ArrayList<>();
        for (int num : arr) {
            if (num == 0) zeroCount++;
            else positives.add(num);
        }

        int[] dp = new int[K + 1];
        dp[0] = 1;

        for (int num : positives) {
            for (int t = K; t >= num; t--) {
                dp[t] = (dp[t] + dp[t - num]) % MOD;
            }
        }

        long ways = dp[K];
        // Multiply by 2^zeroCount modulo MOD
        long factor = 1;
        long base = 2;
        int p = zeroCount;
        while (p > 0) {
            if ((p & 1) == 1) factor = (factor * base) % MOD;
            base = (base * base) % MOD;
            p >>= 1;
        }

        return (int) ((ways * factor) % MOD);
    }

    // ========================================================================
    // Implementation 7: Negative Numbers via Coordinate Shift / Offset Array
    // Time: O(n * (maxSum - minSum)), Space: O(maxSum - minSum)
    // Used when sum range is bounded (e.g. <= 10^5), such as LeetCode 494.
    // ========================================================================
    public int countSubsetsWithNegativesOffset(int[] arr, int K) {
        int minSum = 0, maxSum = 0;
        for (int num : arr) {
            if (num < 0) minSum += num;
            else maxSum += num;
        }

        // Target K is impossible if it falls outside the achievable range [minSum, maxSum]
        if (K < minSum || K > maxSum) return 0;

        int offset = Math.abs(minSum);
        int totalRange = maxSum - minSum + 1;
        int[] dp = new int[totalRange];

        // Base case: Empty set produces sum = 0, which maps to index 'offset'
        dp[offset] = 1;

        for (int num : arr) {
            int[] next = new int[totalRange];
            for (int sum = minSum; sum <= maxSum; sum++) {
                int currentIdx = sum + offset;
                if (dp[currentIdx] == 0) continue;

                // Choice 1: Do not pick current element
                next[currentIdx] = (next[currentIdx] + dp[currentIdx]) % MOD;

                // Choice 2: Pick current element
                int newSum = sum + num;
                if (newSum >= minSum && newSum <= maxSum) {
                    int newIdx = newSum + offset;
                    next[newIdx] = (next[newIdx] + dp[currentIdx]) % MOD;
                }
            }
            dp = next;
        }

        return dp[K + offset];
    }

    // ========================================================================
    // Implementation 8: Negative Numbers via HashMap (Sparse Dynamic Table)
    // Time: O(n * unique_sums), Space: O(unique_sums)
    // Used when numbers are large or intermediate sums are sparse.
    // ========================================================================
    public int countSubsetsWithNegativesMap(int[] arr, int K) {
        Map<Integer, Integer> dp = new HashMap<>();
        dp.put(0, 1); // Empty set gives sum 0

        for (int num : arr) {
            Map<Integer, Integer> next = new HashMap<>(dp); // notPick
            for (Map.Entry<Integer, Integer> entry : dp.entrySet()) {
                int prevSum = entry.getKey();
                int ways = entry.getValue();

                int newSum = prevSum + num;
                next.put(newSum, (next.getOrDefault(newSum, 0) + ways) % MOD);
            }
            dp = next;
        }

        return dp.getOrDefault(K, 0);
    }

    // ========================================================================
    // Visual Trace Demonstration Helper
    // ========================================================================
    public static void countSubsetsWithTrace(int[] arr, int K) {
        System.out.println("\n  === TRACE: Count Subsets With Sum K ===");
        System.out.println("  Array: " + Arrays.toString(arr) + " | Target K: " + K);

        int[] dp = new int[K + 1];
        dp[0] = 1;
        System.out.printf("  Initial dp: %s\n", Arrays.toString(dp));

        for (int i = 0; i < arr.length; i++) {
            int num = arr[i];
            for (int t = K; t >= num; t--) {
                dp[t] = (dp[t] + dp[t - num]) % MOD;
            }
            System.out.printf("  After item %d (val=%d): %s\n", i, num, Arrays.toString(dp));
        }
        System.out.printf("  --> Total Subsets with Sum %d: %d\n", K, dp[K]);
    }

    // ========================================================================
    // Comprehensive Test Runner (14 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        CountSubsetsWithSumK solver = new CountSubsetsWithSumK();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 04: Count Subsets with Sum K (DP-17 / Perfect Sum)");
        System.out.println(" Multi-Tier Verification & Zero Hazard Audit");
        System.out.println("============================================================================");

        int[][] testArrays = {
            // 1. User example: [1, 2, 3], K = 4 -> {1, 3} => 1
            {1, 2, 3},
            // 2. Standard multi-subset: [1, 2, 3, 3], K = 6 -> {1, 2, 3}, {1, 2, 3}, {3, 3} => 3
            {1, 2, 3, 3},
            // 3. Array with single zero: [0, 1], K = 1 -> {1}, {0, 1} => 2
            {0, 1},
            // 4. Array with multiple zeros: [0, 0, 1], K = 1 -> {1}, {0,1}, {0,1}, {0,0,1} => 4
            {0, 0, 1},
            // 5. Target 0 with only zeros: [0, 0], K = 0 -> {}, {0}, {0}, {0, 0} => 4
            {0, 0},
            // 6. Target 0 with positive numbers: [1, 2, 3], K = 0 -> {} => 1
            {1, 2, 3},
            // 7. Single element equals K: [5], K = 5 -> {5} => 1
            {5},
            // 8. Single zero element, K = 0: [0], K = 0 -> {}, {0} => 2
            {0},
            // 9. Impossible target: [2, 4, 6], K = 5 -> 0
            {2, 4, 6},
            // 10. Target larger than sum: [1, 2], K = 10 -> 0
            {1, 2},
            // 11. All 1s: [1, 1, 1, 1], K = 2 -> 4C2 = 6
            {1, 1, 1, 1},
            // 12. Mix of zeros and positives: [5, 2, 3, 10, 6, 8], K = 10 -> {10}, {5, 2, 3}, {2, 8} => 3
            {5, 2, 3, 10, 6, 8},
            // 13. Zeros with mix: [0, 5, 2, 3, 10, 6, 8], K = 10 -> 3 * 2^1 = 6
            {0, 5, 2, 3, 10, 6, 8},
            // 14. Three zeros with mix: [0, 0, 0, 5, 5], K = 10 -> 1 * 2^3 = 8
            {0, 0, 0, 5, 5}
        };

        int[] targets = {
            4,   // 1
            6,   // 2
            1,   // 3
            1,   // 4
            0,   // 5
            0,   // 6
            5,   // 7
            0,   // 8
            5,   // 9
            10,  // 10
            2,   // 11
            10,  // 12
            10,  // 13
            10   // 14
        };

        int[] expected = {
            1,   // 1
            3,   // 2
            2,   // 3
            4,   // 4
            4,   // 5
            1,   // 6
            1,   // 7
            2,   // 8
            0,   // 9
            0,   // 10
            6,   // 11
            3,   // 12
            6,   // 13
            8    // 14
        };

        String[] descriptions = {
            "User Ex: [1, 2, 3], K=4",
            "Multi-way: [1, 2, 3, 3], K=6",
            "Single zero: [0, 1], K=1",
            "Two zeros: [0, 0, 1], K=1",
            "Target 0 with zeros [0, 0], K=0",
            "Target 0 positives [1, 2, 3], K=0",
            "Single element match [5], K=5",
            "Single zero [0], K=0",
            "Impossible parity [2, 4, 6], K=5",
            "Target > totalSum [1, 2], K=10",
            "All 1s combinatorics [1, 1, 1, 1], K=2",
            "Mix: [5, 2, 3, 10, 6, 8], K=10",
            "Mix with 1 zero (doubled)",
            "Mix with 3 zeros (x8)"
        };

        for (int t = 0; t < testArrays.length; t++) {
            total++;
            int[] arr = testArrays[t];
            int K = targets[t];
            int exp = expected[t];

            int resUser = solver.countSubsetsUser(arr, K);
            int resRec  = solver.countSubsetsRec(arr, K);
            int resMemo = solver.countSubsetsMemo(arr, K);
            int resTab  = solver.countSubsetsTab(arr, K);
            int res1D   = solver.countSubsets1D(arr, K);
            int resZero = solver.countSubsetsZeroFactoring(arr, K);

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
        System.out.println(" Negative Numbers Extension: Offset Array vs. HashMap");
        System.out.println("============================================================================");

        int[][] negArrays = {
            // 1. Mixed positives and negatives: [2, -1, 3], K = 2 -> {2}, {-1, 3} => 2
            {2, -1, 3},
            // 2. Symmetric cancellations: [-2, -1, 0, 1, 2], K = 0 -> 8
            {-2, -1, 0, 1, 2},
            // 3. Simple opposite pair: [-5, 5], K = 0 -> {}, {-5, 5} => 2
            {-5, 5},
            // 4. Impossible positive target: [1, -1], K = 2 -> 0
            {1, -1},
            // 5. Purely negative array: [-1, -2, -3], K = -5 -> {-2, -3} => 1
            {-1, -2, -3},
            // 6. Target zero with duplicates: [-1, 1, -1, 1], K = 0 -> 6
            {-1, 1, -1, 1}
        };

        int[] negTargets = {2, 0, 0, 2, -5, 0};
        int[] negExpected = {2, 8, 2, 0, 1, 6};
        String[] negDescriptions = {
            "Mixed: [2, -1, 3], K=2",
            "Symmetric: [-2, -1, 0, 1, 2], K=0",
            "Opposite pair: [-5, 5], K=0",
            "Impossible K: [1, -1], K=2",
            "All negatives: [-1, -2, -3], K=-5",
            "Duplicates: [-1, 1, -1, 1], K=0"
        };

        int negPassed = 0;
        for (int t = 0; t < negArrays.length; t++) {
            total++;
            int[] arr = negArrays[t];
            int K = negTargets[t];
            int exp = negExpected[t];

            int resOffset = solver.countSubsetsWithNegativesOffset(arr, K);
            int resMap = solver.countSubsetsWithNegativesMap(arr, K);

            if (resOffset == exp && resMap == exp) {
                passed++;
                negPassed++;
                System.out.printf("NegTest %2d: %-35s | Expected: %4d -> [PASS] (Offset: %d, Map: %d)\n",
                        (t + 1), negDescriptions[t], exp, resOffset, resMap);
            } else {
                System.out.printf("NegTest %2d: %-35s | Expected: %4d -> [FAIL] (Offset: %d, Map: %d)\n",
                        (t + 1), negDescriptions[t], exp, resOffset, resMap);
            }
        }

        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (User Example: [1, 2, 3], K = 4)");
        System.out.println("============================================================================");
        countSubsetsWithTrace(testArrays[0], targets[0]);

        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d tests: 14 Non-Neg + %d Negative)\n",
                passed, (total - passed), total, negArrays.length);
        System.out.println("============================================================================");
    }
}
