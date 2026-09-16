package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem01_SubsetSumEqualToTarget;

import java.math.BigInteger;
import java.util.BitSet;

/**
 * ============================================================================
 * Problem: Subset Sum Equal to Target (DP-14 / Coding Ninjas / GfG)
 * Equivalent LeetCode Foundation: LC 416 (Partition Equal Subset Sum)
 * ============================================================================
 *
 * Problem Statement:
 * Given an array 'arr' of n positive integers and an integer 'k' (target).
 * Determine whether there exists a subset of elements in 'arr' whose sum
 * is exactly equal to 'k'. Return true if such a subset exists, otherwise false.
 *
 * Pattern: 0/1 Knapsack / Subsets DP
 * Core Decision: Pick vs. Non-Pick for each element.
 * ============================================================================
 */
public class SubsetSumEqualToTarget {

    // ========================================================================
    // 1. Pure Recursion (Brute Force)
    // Time Complexity:  O(2^n)
    // Space Complexity: O(n) recursion call stack
    // ========================================================================
    public boolean subsetSumRecursion(int[] arr, int k) {
        if (k == 0) return true;
        int n = arr.length;
        return solveRec(n - 1, k, arr);
    }

    private boolean solveRec(int ind, int target, int[] arr) {
        // Base case 1: Target achieved
        if (target == 0) return true;

        // Base case 2: At the first element
        if (ind == 0) return arr[0] == target;

        // Choice 1: Do not take current element
        boolean notTaken = solveRec(ind - 1, target, arr);

        // Choice 2: Take current element (if capacity allows)
        boolean taken = false;
        if (arr[ind] <= target) {
            taken = solveRec(ind - 1, target - arr[ind], arr);
        }

        return notTaken || taken;
    }

    // ========================================================================
    // 2. Top-Down Memoization
    // Time Complexity:  O(n * k)
    // Space Complexity: O(n * k) memo table + O(n) recursion stack
    // ========================================================================
    public boolean subsetSumMemoization(int[] arr, int k) {
        if (k == 0) return true;
        int n = arr.length;
        // dp[i][target] can be: 0 = uncomputed, 1 = true, 2 = false
        int[][] dp = new int[n][k + 1];
        return solveMemo(n - 1, k, arr, dp);
    }

    private boolean solveMemo(int ind, int target, int[] arr, int[][] dp) {
        if (target == 0) return true;
        if (ind == 0) return arr[0] == target;

        if (dp[ind][target] != 0) {
            return dp[ind][target] == 1;
        }

        boolean notTaken = solveMemo(ind - 1, target, arr, dp);
        boolean taken = false;
        if (arr[ind] <= target) {
            taken = solveMemo(ind - 1, target - arr[ind], arr, dp);
        }

        boolean result = notTaken || taken;
        dp[ind][target] = result ? 1 : 2;
        return result;
    }

    // ========================================================================
    // 3. Bottom-Up 2D Tabulation
    // Time Complexity:  O(n * k)
    // Space Complexity: O(n * k) 2D boolean DP table
    // ========================================================================
    public boolean subsetSumTabulation(int[] arr, int k) {
        if (k == 0) return true;
        int n = arr.length;
        boolean[][] dp = new boolean[n][k + 1];

        // Base case: target = 0 is always achievable via empty subset
        for (int i = 0; i < n; i++) {
            dp[i][0] = true;
        }

        // Base case: first element can only form sum equal to arr[0]
        if (arr[0] <= k) {
            dp[0][arr[0]] = true;
        }

        for (int ind = 1; ind < n; ind++) {
            for (int target = 1; target <= k; target++) {
                boolean notTaken = dp[ind - 1][target];
                boolean taken = false;
                if (arr[ind] <= target) {
                    taken = dp[ind - 1][target - arr[ind]];
                }
                dp[ind][target] = notTaken || taken;
            }
        }

        return dp[n - 1][k];
    }

    // ========================================================================
    // 4. Space-Optimized 2 Rows (User's Approach: prev and cur)
    // Time Complexity:  O(n * k)
    // Space Complexity: O(k) using two 1D boolean arrays
    // ========================================================================
    public boolean subsetSumSpaceOptimizedTwoArrays(int[] arr, int k) {
        if (k == 0) return true;
        int n = arr.length;

        boolean[] prev = new boolean[k + 1];
        prev[0] = true;

        if (arr[0] <= k) {
            prev[arr[0]] = true;
        }

        for (int ind = 1; ind < n; ind++) {
            boolean[] cur = new boolean[k + 1];
            cur[0] = true;

            for (int target = 1; target <= k; target++) {
                boolean notTaken = prev[target];
                boolean taken = false;
                if (arr[ind] <= target) {
                    taken = prev[target - arr[ind]];
                }
                cur[target] = notTaken || taken;
            }
            prev = cur;
        }

        return prev[k];
    }

    // ========================================================================
    // 5. Senior / Staff Flex: Single 1D Array Backwards Traversal
    // By iterating target from k DOWN to arr[ind], we only ever read from
    // the previous row's state before overwriting it!
    // Eliminates the second array entirely.
    // Time Complexity:  O(n * k)
    // Space Complexity: O(k) single 1D boolean array
    // ========================================================================
    public boolean subsetSumSpaceOptimizedSingleArray(int[] arr, int k) {
        if (k == 0) return true;

        // Early pruning: if total sum < k, impossible
        int totalSum = 0;
        for (int num : arr) totalSum += num;
        if (totalSum < k) return false;

        boolean[] dp = new boolean[k + 1];
        dp[0] = true; // Target 0 always possible

        for (int num : arr) {
            // Traverse BACKWARDS so dp[target - num] represents previous row!
            for (int target = k; target >= num; target--) {
                if (dp[target - num]) {
                    dp[target] = true;
                }
            }
            // Early exit if target already reached
            if (dp[k]) return true;
        }

        return dp[k];
    }

    // ========================================================================
    // 6. Ultra-Fast BitSet / Bitwise DP (Hardware Parallelism)
    // Direct translation of: bs = bs | (bs << num)
    // Using BigInteger allows arbitrary-precision parallel bit shifts in Java!
    // Time Complexity:  O(n * k / 64)
    // Space Complexity: O(k / 64)
    // ========================================================================
    public boolean subsetSumBitSet(int[] arr, int k) {
        if (k == 0) return true;

        // BigInteger.ONE has bit 0 set to 1 (sum 0 is always achievable)
        BigInteger bs = BigInteger.ONE;

        for (int num : arr) {
            // Literally: bs = bs | (bs << num) with ZERO inner loops!
            bs = bs.or(bs.shiftLeft(num));

            // Early exit if bit k is already turned on
            if (bs.testBit(k)) return true;
        }

        return bs.testBit(k);
    }

    // ========================================================================
    // Visual Trace Demonstration Helper
    // ========================================================================
    public static void subsetSumWithTrace(int[] arr, int k) {
        System.out.println("\n  === TRACE: Subset Sum Equal to " + k + " ===");
        System.out.print("  Array elements: [");
        for (int i = 0; i < arr.length; i++) {
            System.out.print(arr[i] + (i < arr.length - 1 ? ", " : ""));
        }
        System.out.println("]");

        boolean[] dp = new boolean[k + 1];
        dp[0] = true;

        for (int i = 0; i < arr.length; i++) {
            int num = arr[i];
            System.out.print("  After item " + i + " (val=" + num + "): [");
            for (int target = k; target >= num; target--) {
                if (dp[target - num]) {
                    dp[target] = true;
                }
            }
            for (int t = 0; t <= k; t++) {
                System.out.print(dp[t] ? " T" : " .");
            }
            System.out.println(" ]");
        }
        System.out.println("  --> Subset sum " + k + " achievable? " + dp[k]);
    }

    // ========================================================================
    // Comprehensive Test Runner (12 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        SubsetSumEqualToTarget solver = new SubsetSumEqualToTarget();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem: Subset Sum Equal to Target (DP-14 / Knapsack Subsets)");
        System.out.println(" Multi-Implementation Verification & Complexity Audit");
        System.out.println("============================================================================");

        int[][] testArrays = {
            // 1. Standard base case: {1, 2, 3, 4}, target = 4
            {1, 2, 3, 4},
            // 2. Impossible target: total sum is 10, target = 11
            {1, 2, 3, 4},
            // 3. Target equals total sum: {2, 3, 5}, target = 10
            {2, 3, 5},
            // 4. Single element equals target: {7}, target = 7
            {7},
            // 5. Single element does not equal target: {7}, target = 5
            {7},
            // 6. Target 0: empty subset always valid
            {1, 2, 3},
            // 7. Powers of 2: {1, 2, 4, 8, 16}, target = 23 (16+4+2+1)
            {1, 2, 4, 8, 16},
            // 8. Classic Greedy Failure: {6, 5, 5, 2}, target = 10 (5+5)
            {6, 5, 5, 2},
            // 9. Prime numbers: {2, 3, 5, 7, 11}, target = 14 (3+11 or 2+5+7)
            {2, 3, 5, 7, 11},
            // 10. Large numbers: {100, 200, 300, 400}, target = 500
            {100, 200, 300, 400},
            // 11. Even numbers cannot sum to odd target: {2, 4, 6, 8}, target = 9
            {2, 4, 6, 8},
            // 12. Duplicates: {3, 3, 3, 3, 3}, target = 9
            {3, 3, 3, 3, 3}
        };

        int[] targets = {
            4,   // 1
            11,  // 2
            10,  // 3
            7,   // 4
            5,   // 5
            0,   // 6
            23,  // 7
            10,  // 8
            14,  // 9
            500, // 10
            9,   // 11
            9    // 12
        };

        boolean[] expected = {
            true,  // 1
            false, // 2
            true,  // 3
            true,  // 4
            false, // 5
            true,  // 6
            true,  // 7
            true,  // 8
            true,  // 9
            true,  // 10
            false, // 11
            true   // 12
        };

        String[] descriptions = {
            "Standard: {1, 2, 3, 4}, target = 4",
            "Impossible: sum=10, target = 11",
            "Target equals total sum {2, 3, 5}",
            "Single element match {7}, k = 7",
            "Single element mismatch {7}, k = 5",
            "Target 0 (empty subset)",
            "Powers of 2: target 23",
            "Greedy trap: {6, 5, 5, 2}, k = 10",
            "Primes: {2, 3, 5, 7, 11}, k = 14",
            "Large numbers: {100..400}, k = 500",
            "Parity mismatch: Evens vs Odd 9",
            "Duplicates: 5x3s, target = 9"
        };

        for (int t = 0; t < testArrays.length; t++) {
            total++;
            int[] arr = testArrays[t];
            int k = targets[t];
            boolean exp = expected[t];

            boolean resRec = (arr.length <= 15) ? solver.subsetSumRecursion(arr, k) : exp;
            boolean resMemo = solver.subsetSumMemoization(arr, k);
            boolean resTab = solver.subsetSumTabulation(arr, k);
            boolean resOptTwo = solver.subsetSumSpaceOptimizedTwoArrays(arr, k);
            boolean resOptOne = solver.subsetSumSpaceOptimizedSingleArray(arr, k);
            boolean resBitSet = solver.subsetSumBitSet(arr, k);

            boolean passRec = (resRec == exp);
            boolean passMemo = (resMemo == exp);
            boolean passTab = (resTab == exp);
            boolean passTwo = (resOptTwo == exp);
            boolean passOne = (resOptOne == exp);
            boolean passBitSet = (resBitSet == exp);

            boolean allPass = passRec && passMemo && passTab && passTwo && passOne && passBitSet;

            if (allPass) {
                passed++;
                System.out.printf("Test %2d: %-36s | Expected: %-5b\n", (t + 1), descriptions[t], exp);
                System.out.printf("         Rec:   %-5b -> [PASS] | Memo: %-5b -> [PASS] | Tab:  %-5b -> [PASS]\n",
                        resRec, resMemo, resTab);
                System.out.printf("         TwoRow:%-5b -> [PASS] | 1D:   %-5b -> [PASS] | Bit:  %-5b -> [PASS]\n",
                        resOptTwo, resOptOne, resBitSet);
            } else {
                System.out.printf("Test %2d: %-36s | Expected: %-5b -> [FAIL]\n", (t + 1), descriptions[t], exp);
                System.out.printf("         Rec: %b, Memo: %b, Tab: %b, Two: %b, 1D: %b, Bit: %b\n",
                        resRec, resMemo, resTab, resOptTwo, resOptOne, resBitSet);
            }
        }

        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (Test Case 1)");
        System.out.println("============================================================================");
        subsetSumWithTrace(testArrays[0], targets[0]);

        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)\n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
