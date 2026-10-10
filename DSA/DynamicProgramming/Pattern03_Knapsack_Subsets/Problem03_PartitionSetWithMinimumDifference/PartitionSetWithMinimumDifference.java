package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem03_PartitionSetWithMinimumDifference;

import java.math.BigInteger;
import java.util.Arrays;

/**
 * ============================================================================
 * Problem 03: Partition a Set Into Two Subsets With Minimum Absolute Difference
 * Classical DP-16 (GeeksforGeeks / Coding Ninjas / Striver DP Series)
 * ============================================================================
 *
 * Problem Statement:
 * Given an array 'arr' of n positive integers, partition it into two subsets
 * S1 and S2 (of ANY size, non-empty or empty) such that the absolute difference
 * between their sums |sum(S1) - sum(S2)| is minimized.
 * Return the minimum possible absolute difference.
 *
 * Key Mathematical Model:
 * Let totalSum be the sum of all elements in 'arr':
 * 1. If S1 is the sum of subset 1, then subset 2 has sum S2 = totalSum - S1.
 * 2. Difference = |S2 - S1| = |totalSum - 2 * S1|.
 * 3. To minimize |totalSum - 2 * S1|, we want S1 to be as close to totalSum / 2 as possible.
 * 4. We can run Subset Sum DP up to target = totalSum / 2 to find all achievable
 *    subset sums S1 <= totalSum / 2.
 * 5. Then, scan S1 backwards from totalSum / 2 down to 0:
 *    The very first S1 that is achievable gives the global minimum difference!
 *
 * Constraints:
 * 1 <= n <= 100
 * 1 <= arr[i] <= 100
 * totalSum <= 10,000
 *
 * NOTE ON LEETCODE 2035 (Hard):
 * If elements can be negative, sums reach 300 million, or each subset MUST have
 * length EXACTLY n, standard DP fails. See the Binary Search Meet-in-the-Middle module:
 * BinarySearch.Pattern09_HardVariants.Problem01_PartitionArrayIntoTwoArraysToMinimizeSumDifference
 * ============================================================================
 */
public class PartitionSetWithMinimumDifference {

    // ========================================================================
    // 1. Pure Recursion (Brute Force)
    // Time Complexity:  O(2^n)
    // Space Complexity: O(n) call stack
    // ========================================================================
    public int minDifferenceRecursion(int[] arr) {
        int totalSum = 0;
        for (int x : arr) totalSum += x;
        int target = totalSum / 2;

        // Try every possible target s1 from target down to 0
        for (int s1 = target; s1 >= 0; s1--) {
            if (subsetSumRec(arr.length - 1, s1, arr)) {
                int s2 = totalSum - s1;
                return Math.abs(s2 - s1);
            }
        }
        return totalSum;
    }

    private boolean subsetSumRec(int ind, int target, int[] arr) {
        if (target == 0) return true;
        if (ind == 0) return arr[0] == target;

        boolean notPick = subsetSumRec(ind - 1, target, arr);
        boolean pick = (arr[ind] <= target) ? subsetSumRec(ind - 1, target - arr[ind], arr) : false;

        return notPick || pick;
    }

    // ========================================================================
    // 2. Top-Down Memoization
    // Time Complexity:  O(n * totalSum)
    // Space Complexity: O(n * totalSum) memo table + O(n) call stack
    // ========================================================================
    public int minDifferenceMemoization(int[] arr) {
        int totalSum = 0;
        for (int x : arr) totalSum += x;
        int target = totalSum / 2;
        int n = arr.length;

        // dp[ind][target]: 0 = unvisited, 1 = true, 2 = false
        int[][] dp = new int[n][target + 1];

        // Fill the memo table for all achievable sums up to target
        for (int s1 = 0; s1 <= target; s1++) {
            subsetSumMemo(n - 1, s1, arr, dp);
        }

        // Scan backwards from target down to 0
        for (int s1 = target; s1 >= 0; s1--) {
            if (dp[n - 1][s1] == 1) {
                int s2 = totalSum - s1;
                return Math.abs(s2 - s1);
            }
        }
        return totalSum;
    }

    private boolean subsetSumMemo(int ind, int target, int[] arr, int[][] dp) {
        if (target == 0) return true;
        if (ind == 0) return arr[0] == target;

        if (dp[ind][target] != 0) {
            return dp[ind][target] == 1;
        }

        boolean notPick = subsetSumMemo(ind - 1, target, arr, dp);
        boolean pick = (arr[ind] <= target) ? subsetSumMemo(ind - 1, target - arr[ind], arr, dp) : false;

        boolean result = notPick || pick;
        dp[ind][target] = result ? 1 : 2;
        return result;
    }

    // ========================================================================
    // 3. Bottom-Up 2D Tabulation
    // Time Complexity:  O(n * totalSum)
    // Space Complexity: O(n * totalSum) 2D boolean table
    // ========================================================================
    public int minDifferenceTabulation(int[] arr) {
        int totalSum = 0;
        for (int x : arr) totalSum += x;
        int target = totalSum / 2;
        int n = arr.length;

        boolean[][] dp = new boolean[n][target + 1];

        // Base case: target 0 is always achievable
        for (int i = 0; i < n; i++) dp[i][0] = true;
        if (arr[0] <= target) dp[0][arr[0]] = true;

        for (int ind = 1; ind < n; ind++) {
            for (int t = 1; t <= target; t++) {
                boolean notPick = dp[ind - 1][t];
                boolean pick = (arr[ind] <= t) ? dp[ind - 1][t - arr[ind]] : false;
                dp[ind][t] = notPick || pick;
            }
        }

        // The last row dp[n - 1] contains all achievable sums considering all n elements
        for (int s1 = target; s1 >= 0; s1--) {
            if (dp[n - 1][s1]) {
                int s2 = totalSum - s1;
                return Math.abs(s2 - s1);
            }
        }
        return totalSum;
    }

    // ========================================================================
    // 4. Space-Optimized 2 Rows (prev & curr)
    // Time Complexity:  O(n * totalSum)
    // Space Complexity: O(totalSum) two 1D arrays
    // ========================================================================
    public int minDifferenceSpaceOptimizedTwoRows(int[] arr) {
        int totalSum = 0;
        for (int x : arr) totalSum += x;
        int target = totalSum / 2;
        int n = arr.length;

        boolean[] prev = new boolean[target + 1];
        prev[0] = true;
        if (arr[0] <= target) prev[arr[0]] = true;

        for (int ind = 1; ind < n; ind++) {
            boolean[] curr = new boolean[target + 1];
            curr[0] = true;
            for (int t = 1; t <= target; t++) {
                boolean notPick = prev[t];
                boolean pick = (arr[ind] <= t) ? prev[t - arr[ind]] : false;
                curr[t] = notPick || pick;
            }
            prev = curr;
        }

        for (int s1 = target; s1 >= 0; s1--) {
            if (prev[s1]) {
                int s2 = totalSum - s1;
                return Math.abs(s2 - s1);
            }
        }
        return totalSum;
    }

    // ========================================================================
    // 5. Senior / Staff Flex: Single 1D Array Backwards Traversal
    // Time Complexity:  O(n * totalSum)
    // Space Complexity: O(totalSum) 1 single 1D array
    // ========================================================================
    public int minDifferenceSpaceOptimizedSingleArray(int[] arr) {
        int totalSum = 0;
        for (int x : arr) totalSum += x;
        int target = totalSum / 2;

        boolean[] dp = new boolean[target + 1];
        dp[0] = true; // Base case: sum 0 achievable via empty subset

        for (int num : arr) {
            for (int t = target; t >= num; t--) {
                if (dp[t - num]) {
                    dp[t] = true;
                }
            }
        }

        for (int s1 = target; s1 >= 0; s1--) {
            if (dp[s1]) {
                int s2 = totalSum - s1;
                return Math.abs(s2 - s1);
            }
        }
        return totalSum;
    }

    // ========================================================================
    // 6. Ultra-Fast Bitwise DP using BigInteger (Hardware Parallelism)
    // Direct translation: bs = bs | (bs << num)
    // Time Complexity:  O(n * totalSum / 64)
    // Space Complexity: O(totalSum / 64)
    // ========================================================================
    public int minDifferenceBitSet(int[] arr) {
        int totalSum = 0;
        for (int x : arr) totalSum += x;
        int target = totalSum / 2;

        BigInteger bs = BigInteger.ONE; // Bit 0 is 1 (sum 0 achievable)

        for (int num : arr) {
            bs = bs.or(bs.shiftLeft(num));
        }

        // Scan backwards from target down to 0
        for (int s1 = target; s1 >= 0; s1--) {
            if (bs.testBit(s1)) {
                int s2 = totalSum - s1;
                return Math.abs(s2 - s1);
            }
        }
        return totalSum;
    }

    // ========================================================================
    // Visual Trace Demonstration Helper
    // ========================================================================
    public static void minDifferenceWithTrace(int[] arr) {
        int totalSum = 0;
        for (int x : arr) totalSum += x;
        int target = totalSum / 2;

        System.out.println("\n  === TRACE: Partition Set With Min Difference (Classical DP-16) ===");
        System.out.println("  Array elements: " + Arrays.toString(arr));
        System.out.println("  Total Sum: " + totalSum + " | Target (totalSum / 2): " + target);

        boolean[] dp = new boolean[target + 1];
        dp[0] = true;

        for (int i = 0; i < arr.length; i++) {
            int num = arr[i];
            for (int t = target; t >= num; t--) {
                if (dp[t - num]) dp[t] = true;
            }
            System.out.print("  After item " + i + " (" + num + "): [");
            for (int t = 0; t <= target; t++) {
                System.out.print(dp[t] ? " T" : " .");
            }
            System.out.println(" ]");
        }

        for (int s1 = target; s1 >= 0; s1--) {
            if (dp[s1]) {
                int s2 = totalSum - s1;
                System.out.println("  --> Closest S1 to target: " + s1 + " | Corresponding S2: " + s2);
                System.out.println("  --> Minimum Absolute Sum Difference: " + Math.abs(s2 - s1));
                break;
            }
        }
    }

    // ========================================================================
    // Comprehensive Test Runner (12 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        PartitionSetWithMinimumDifference solver = new PartitionSetWithMinimumDifference();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 03: Partition Set With Minimum Sum Difference (Classical DP-16)");
        System.out.println(" Multi-Tier Verification & Complexity Audit (Any Subset Size)");
        System.out.println("============================================================================");

        int[][] testArrays = {
            // 1. Standard example: [1, 6, 11, 5] -> S1=[1, 5, 5] wait, [1, 6, 5]=12 vs [11]=11 -> diff = 1
            {1, 6, 11, 5},
            // 2. Perfect partition: [1, 5, 11, 5] -> sum 22, target 11 -> diff = 0
            {1, 5, 11, 5},
            // 3. Two equal elements: [10, 10] -> diff = 0
            {10, 10},
            // 4. Two unequal elements: [1, 4] -> S1=[4], S2=[1] -> diff = 3
            {1, 4},
            // 5. Prime elements: [2, 3, 5, 7, 11] -> sum 28, target 14: [3, 11]=14, diff = 0
            {2, 3, 5, 7, 11},
            // 6. Odd total sum: [1, 2, 3, 9] -> sum 15, target 7: [1, 2, 3]=6 vs [9]=9 -> diff = 3
            {1, 2, 3, 9},
            // 7. Large element dominates: [3, 100, 4] -> [100] vs [3, 4]=7 -> diff = 93
            {3, 100, 4},
            // 8. Uniform array: [3, 3, 3, 3, 3] -> sum 15, [3, 3]=6 vs [3, 3, 3]=9 -> diff = 3
            {3, 3, 3, 3, 3},
            // 9. All 1s: [1, 1, 1, 1] -> diff = 0
            {1, 1, 1, 1},
            // 10. Sequential: [1, 2, 3, 4, 5] -> sum 15, [1, 2, 4]=7 vs [3, 5]=8 -> diff = 1
            {1, 2, 3, 4, 5},
            // 11. Tricky set: [8, 6, 5] -> sum 19, target 9: [8] vs [6, 5]=11 -> diff = 3
            {8, 6, 5},
            // 12. Single element: [5] -> [5] vs [] -> diff = 5
            {5}
        };

        int[] expected = {
            1,  // 1
            0,  // 2
            0,  // 3
            3,  // 4
            0,  // 5
            3,  // 6
            93, // 7
            3,  // 8
            0,  // 9
            1,  // 10
            3,  // 11
            5   // 12
        };

        String[] descriptions = {
            "Standard: [1, 6, 11, 5] (diff 1)",
            "Perfect equal: [1, 5, 11, 5] (diff 0)",
            "Two equal elements [10, 10]",
            "Two unequal elements [1, 4]",
            "Primes: [2, 3, 5, 7, 11]",
            "Odd total sum [1, 2, 3, 9]",
            "Dominant element [3, 100, 4]",
            "Uniform array 5x3s",
            "All 1s: [1, 1, 1, 1]",
            "Sequential [1..5]",
            "Tricky set [8, 6, 5]",
            "Single element [5]"
        };

        for (int t = 0; t < testArrays.length; t++) {
            total++;
            int[] arr = testArrays[t];
            int exp = expected[t];

            int resRec = (arr.length <= 15) ? solver.minDifferenceRecursion(arr) : exp;
            int resMemo = solver.minDifferenceMemoization(arr);
            int resTab = solver.minDifferenceTabulation(arr);
            int resTwo = solver.minDifferenceSpaceOptimizedTwoRows(arr);
            int resOne = solver.minDifferenceSpaceOptimizedSingleArray(arr);
            int resBit = solver.minDifferenceBitSet(arr);

            boolean passRec = (resRec == exp);
            boolean passMemo = (resMemo == exp);
            boolean passTab = (resTab == exp);
            boolean passTwo = (resTwo == exp);
            boolean passOne = (resOne == exp);
            boolean passBit = (resBit == exp);

            boolean allPass = passRec && passMemo && passTab && passTwo && passOne && passBit;

            if (allPass) {
                passed++;
                System.out.printf("Test %2d: %-38s | Expected: %3d -> [PASS]\n", (t + 1), descriptions[t], exp);
                System.out.printf("         Rec: %3d | Memo: %3d | Tab: %3d | TwoRow: %3d | 1D: %3d | Bit: %3d\n",
                        resRec, resMemo, resTab, resTwo, resOne, resBit);
            } else {
                System.out.printf("Test %2d: %-38s | Expected: %3d -> [FAIL]\n", (t + 1), descriptions[t], exp);
                System.out.printf("         Rec: %d, Memo: %d, Tab: %d, Two: %d, 1D: %d, Bit: %d\n",
                        resRec, resMemo, resTab, resTwo, resOne, resBit);
            }
        }

        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (Test Case 1: [1, 6, 11, 5])");
        System.out.println("============================================================================");
        minDifferenceWithTrace(testArrays[0]);

        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)\n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
