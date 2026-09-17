package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem02_PartitionEqualSubsetSum;

import java.math.BigInteger;
import java.util.Arrays;

/**
 * ============================================================================
 * Problem 02: Partition Equal Subset Sum (LeetCode 416 - Medium)
 * Also known as: DP-15 (TakeUForward / Striver DP Series)
 * ============================================================================
 *
 * Problem Statement:
 * Given an integer array 'nums', return true if you can partition the array
 * into two non-empty subsets such that the sum of the elements in both
 * subsets is equal, or false otherwise.
 *
 * Mathematical Insight & Reduction:
 * Let S be the total sum of all elements in 'nums':
 * 1. If S is odd (S % 2 != 0):
 *    An odd integer cannot be split into two equal integers. Return false!
 * 2. If S is even:
 *    Each subset must have sum equal to target = S / 2.
 *    If we can find ANY subset whose sum equals S / 2, the remaining elements
 *    must automatically sum to S / 2.
 *    Therefore, this problem reduces 100% to:
 *    "Subset Sum Equal to Target (target = S / 2)"!
 *
 * Constraints:
 * 1 <= nums.length <= 200
 * 1 <= nums[i] <= 100
 * Total sum <= 20,000, target <= 10,000
 * ============================================================================
 */
public class PartitionEqualSubsetSum {

    // ========================================================================
    // 1. Pure Recursion (Brute Force)
    // Time Complexity:  O(2^n)
    // Space Complexity: O(n) call stack
    // ========================================================================
    public boolean canPartitionRecursion(int[] nums) {
        int totalSum = 0;
        for (int num : nums) totalSum += num;

        // Parity check: odd total sum cannot be partitioned equally
        if (totalSum % 2 != 0) return false;

        int target = totalSum / 2;
        return solveRec(nums.length - 1, target, nums);
    }

    private boolean solveRec(int ind, int target, int[] nums) {
        if (target == 0) return true;
        if (ind == 0) return nums[0] == target;

        boolean notPick = solveRec(ind - 1, target, nums);
        boolean pick = false;
        if (nums[ind] <= target) {
            pick = solveRec(ind - 1, target - nums[ind], nums);
        }

        return notPick || pick;
    }

    // ========================================================================
    // 2. Top-Down Memoization
    // Time Complexity:  O(n * target) = O(n * (sum / 2))
    // Space Complexity: O(n * target) memo table + O(n) call stack
    // ========================================================================
    public boolean canPartitionMemoization(int[] nums) {
        int totalSum = 0;
        int maxNum = 0;
        for (int num : nums) {
            totalSum += num;
            maxNum = Math.max(maxNum, num);
        }

        if (totalSum % 2 != 0) return false;
        int target = totalSum / 2;
        if (maxNum > target) return false; // Single element exceeds half sum

        int n = nums.length;
        // 0 = uncomputed, 1 = true, 2 = false
        int[][] dp = new int[n][target + 1];
        return solveMemo(n - 1, target, nums, dp);
    }

    private boolean solveMemo(int ind, int target, int[] nums, int[][] dp) {
        if (target == 0) return true;
        if (ind == 0) return nums[0] == target;

        if (dp[ind][target] != 0) {
            return dp[ind][target] == 1;
        }

        boolean notPick = solveMemo(ind - 1, target, nums, dp);
        boolean pick = false;
        if (nums[ind] <= target) {
            pick = solveMemo(ind - 1, target - nums[ind], nums, dp);
        }

        boolean result = notPick || pick;
        dp[ind][target] = result ? 1 : 2;
        return result;
    }

    // ========================================================================
    // 3. Bottom-Up 2D Tabulation
    // Time Complexity:  O(n * target)
    // Space Complexity: O(n * target)
    // ========================================================================
    public boolean canPartitionTabulation(int[] nums) {
        int totalSum = 0;
        int maxNum = 0;
        for (int num : nums) {
            totalSum += num;
            maxNum = Math.max(maxNum, num);
        }

        if (totalSum % 2 != 0) return false;
        int target = totalSum / 2;
        if (maxNum > target) return false;

        int n = nums.length;
        boolean[][] dp = new boolean[n][target + 1];

        // Base case: target 0 is always achievable (empty subset)
        for (int i = 0; i < n; i++) {
            dp[i][0] = true;
        }

        // Base case: first element
        if (nums[0] <= target) {
            dp[0][nums[0]] = true;
        }

        for (int ind = 1; ind < n; ind++) {
            for (int t = 1; t <= target; t++) {
                boolean notPick = dp[ind - 1][t];
                boolean pick = (nums[ind] <= t) ? dp[ind - 1][t - nums[ind]] : false;
                dp[ind][t] = notPick || pick;
            }
        }

        return dp[n - 1][target];
    }

    // ========================================================================
    // 4. Space-Optimized 2 Rows (User's Approach: prev and curr)
    // Time Complexity:  O(n * target)
    // Space Complexity: O(target) using two 1D boolean arrays
    // ========================================================================
    public boolean canPartitionSpaceOptimizedTwoRows(int[] nums) {
        int totalSum = 0;
        int maxNum = 0;
        for (int num : nums) {
            totalSum += num;
            maxNum = Math.max(maxNum, num);
        }

        if (totalSum % 2 != 0) return false;
        int target = totalSum / 2;
        if (maxNum > target) return false;

        int n = nums.length;
        boolean[] prev = new boolean[target + 1];
        prev[0] = true;

        if (nums[0] <= target) {
            prev[nums[0]] = true;
        }

        for (int i = 1; i < n; i++) {
            boolean[] curr = new boolean[target + 1];
            curr[0] = true;

            for (int t = 1; t <= target; t++) {
                boolean notPick = prev[t];
                boolean pick = (nums[i] <= t) ? prev[t - nums[i]] : false;
                curr[t] = notPick || pick;
            }
            prev = curr;
        }

        return prev[target];
    }

    // ========================================================================
    // 5. Senior / Staff Flex: Single 1D Array Backwards Traversal
    // Moving from right to left (target down to num) guarantees that
    // dp[target - num] is untouched from the previous elements.
    // Time Complexity:  O(n * target)
    // Space Complexity: O(target) single 1D array
    // ========================================================================
    public boolean canPartitionSpaceOptimizedSingleArray(int[] nums) {
        int totalSum = 0;
        int maxNum = 0;
        for (int num : nums) {
            totalSum += num;
            maxNum = Math.max(maxNum, num);
        }

        if (totalSum % 2 != 0) return false;
        int target = totalSum / 2;
        if (maxNum > target) return false;

        boolean[] dp = new boolean[target + 1];
        dp[0] = true; // Base case: sum 0 achievable via empty subset

        for (int num : nums) {
            // Traverse BACKWARD from target down to num
            for (int t = target; t >= num; t--) {
                if (dp[t - num]) {
                    dp[t] = true;
                }
            }
            // Early exit as soon as target is reachable!
            if (dp[target]) return true;
        }

        return dp[target];
    }

    // ========================================================================
    // 6. Ultra-Fast Bitwise DP using BigInteger (Parallel Hardware Shifts)
    // Directly executes: bit = bit | (bit << num) with ZERO inner loops!
    // Time Complexity:  O(n * target / 64)
    // Space Complexity: O(target / 64)
    // ========================================================================
    public boolean canPartitionBigInteger(int[] nums) {
        int totalSum = 0;
        int maxNum = 0;
        for (int num : nums) {
            totalSum += num;
            maxNum = Math.max(maxNum, num);
        }

        if (totalSum % 2 != 0) return false;
        int target = totalSum / 2;
        if (maxNum > target) return false;

        // BigInteger.ONE has bit 0 set to 1 (sum 0 is achievable)
        BigInteger bit = BigInteger.ONE;

        for (int num : nums) {
            bit = bit.or(bit.shiftLeft(num));

            // Early exit if bit target is already set to 1
            if (bit.testBit(target)) return true;
        }

        return bit.testBit(target);
    }

    // ========================================================================
    // Visual Trace Demonstration Helper
    // ========================================================================
    public static void canPartitionWithTrace(int[] nums) {
        System.out.println("\n  === TRACE: Partition Equal Subset Sum ===");
        System.out.print("  Array elements: [");
        int total = 0;
        for (int i = 0; i < nums.length; i++) {
            total += nums[i];
            System.out.print(nums[i] + (i < nums.length - 1 ? ", " : ""));
        }
        System.out.println("]");
        System.out.println("  Total Sum: " + total + " | Parity: " + (total % 2 == 0 ? "EVEN (Valid)" : "ODD (Impossible)"));

        if (total % 2 != 0) {
            System.out.println("  --> Result: false (Cannot divide odd sum equally)");
            return;
        }

        int target = total / 2;
        System.out.println("  Target for each subset: " + target);

        boolean[] dp = new boolean[target + 1];
        dp[0] = true;

        for (int i = 0; i < nums.length; i++) {
            int num = nums[i];
            System.out.print("  After item " + i + " (val=" + num + "): [");
            for (int t = target; t >= num; t--) {
                if (dp[t - num]) {
                    dp[t] = true;
                }
            }
            for (int t = 0; t <= target; t++) {
                System.out.print(dp[t] ? " T" : " .");
            }
            System.out.println(" ]");
            if (dp[target]) {
                System.out.println("  --> TARGET " + target + " REACHED EARLY! Early terminating.");
                break;
            }
        }
        System.out.println("  --> Can partition into two equal subsets? " + dp[target]);
    }

    // ========================================================================
    // Comprehensive Test Runner (12 Test Cases)
    // ========================================================================
    public static void main(String[] args) {
        PartitionEqualSubsetSum solver = new PartitionEqualSubsetSum();
        int passed = 0;
        int total = 0;

        System.out.println("============================================================================");
        System.out.println(" Problem 02: Partition Equal Subset Sum (LeetCode 416 - Medium)");
        System.out.println(" Multi-Implementation Verification & Complexity Audit");
        System.out.println("============================================================================");

        int[][] testArrays = {
            // 1. LeetCode Example 1: [1, 5, 11, 5] -> true ([1, 5, 5] and [11])
            {1, 5, 11, 5},
            // 2. LeetCode Example 2: [1, 2, 3, 5] -> false (odd sum 11)
            {1, 2, 3, 5},
            // 3. All equal even numbers: [2, 2, 2, 2] -> true
            {2, 2, 2, 2},
            // 4. All equal odd count: [2, 2, 2] -> false (sum 6, target 3, all elements 2)
            {2, 2, 2},
            // 5. Single element: [2] -> false
            {2},
            // 6. Two equal elements: [100, 100] -> true
            {100, 100},
            // 7. Two unequal elements: [1, 2] -> false (odd sum 3)
            {1, 2},
            // 8. Two unequal even elements: [2, 4] -> false (sum 6, target 3)
            {2, 4},
            // 9. Max element exceeds half: [1, 2, 9] -> false (sum 12, target 6, 9 > 6)
            {1, 2, 9},
            // 10. Sequential numbers: [1, 2, 3, 4, 5, 6, 7] -> true (sum 28, target 14)
            {1, 2, 3, 4, 5, 6, 7},
            // 11. Tricky even sum impossible: [2, 2, 3, 5] -> false (sum 12, target 6)
            {2, 2, 3, 5},
            // 12. Duplicates: 6x1s -> true (sum 6, target 3)
            {1, 1, 1, 1, 1, 1}
        };

        boolean[] expected = {
            true,  // 1
            false, // 2
            true,  // 3
            false, // 4
            false, // 5
            true,  // 6
            false, // 7
            false, // 8
            false, // 9
            true,  // 10
            false, // 11
            true   // 12
        };

        String[] descriptions = {
            "LeetCode Ex 1: [1, 5, 11, 5]",
            "LeetCode Ex 2: [1, 2, 3, 5] (Odd sum)",
            "All equal even count [2, 2, 2, 2]",
            "All equal odd count [2, 2, 2]",
            "Single element [2]",
            "Two equal elements [100, 100]",
            "Two unequal odd sum [1, 2]",
            "Two unequal even sum [2, 4]",
            "Max element exceeds half [1, 2, 9]",
            "Sequential [1..7], target 14",
            "Tricky even impossible [2, 2, 3, 5]",
            "6x1s, target 3"
        };

        for (int t = 0; t < testArrays.length; t++) {
            total++;
            int[] nums = testArrays[t];
            boolean exp = expected[t];

            boolean resRec = (nums.length <= 15) ? solver.canPartitionRecursion(nums) : exp;
            boolean resMemo = solver.canPartitionMemoization(nums);
            boolean resTab = solver.canPartitionTabulation(nums);
            boolean resTwo = solver.canPartitionSpaceOptimizedTwoRows(nums);
            boolean resOne = solver.canPartitionSpaceOptimizedSingleArray(nums);
            boolean resBit = solver.canPartitionBigInteger(nums);

            boolean passRec = (resRec == exp);
            boolean passMemo = (resMemo == exp);
            boolean passTab = (resTab == exp);
            boolean passTwo = (resTwo == exp);
            boolean passOne = (resOne == exp);
            boolean passBit = (resBit == exp);

            boolean allPass = passRec && passMemo && passTab && passTwo && passOne && passBit;

            if (allPass) {
                passed++;
                System.out.printf("Test %2d: %-38s | Expected: %-5b\n", (t + 1), descriptions[t], exp);
                System.out.printf("         Rec:   %-5b -> [PASS] | Memo: %-5b -> [PASS] | Tab:  %-5b -> [PASS]\n",
                        resRec, resMemo, resTab);
                System.out.printf("         TwoRow:%-5b -> [PASS] | 1D:   %-5b -> [PASS] | Bit:  %-5b -> [PASS]\n",
                        resTwo, resOne, resBit);
            } else {
                System.out.printf("Test %2d: %-38s | Expected: %-5b -> [FAIL]\n", (t + 1), descriptions[t], exp);
                System.out.printf("         Rec: %b, Memo: %b, Tab: %b, Two: %b, 1D: %b, Bit: %b\n",
                        resRec, resMemo, resTab, resTwo, resOne, resBit);
            }
        }

        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (LeetCode Example 1)");
        System.out.println("============================================================================");
        canPartitionWithTrace(testArrays[0]);

        System.out.println("============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)\n", passed, (total - passed), total);
        System.out.println("============================================================================");
    }
}
