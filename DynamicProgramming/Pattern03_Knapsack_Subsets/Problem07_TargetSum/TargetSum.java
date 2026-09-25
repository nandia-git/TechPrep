package DynamicProgramming.Pattern03_Knapsack_Subsets.Problem07_TargetSum;

import java.util.*;

/**
 * ============================================================================
 * Problem: Target Sum (LeetCode 494)
 * Category: Dynamic Programming - Knapsack / Subsets
 * Difficulty: Medium
 * ============================================================================
 *
 * Problem Statement:
 * You are given an integer array nums and an integer target.
 * You want to build an expression out of nums by adding one of the symbols
 * '+' and '-' before each integer in nums and then concatenate all the integers.
 * Return the number of different expressions that you can build, which evaluates to target.
 *
 * Mathematical Reduction to 0/1 Subset Sum:
 * Let P = subset of elements assigned '+'
 * Let N = subset of elements assigned '-'
 *
 * sum(P) - sum(N) = target
 * sum(P) + sum(N) = totalSum
 * ----------------------------
 * 2 * sum(P) = totalSum + target
 * sum(P) = (totalSum + target) / 2
 *
 * Boundary / Feasibility Conditions:
 * 1. |target| > totalSum  ===> Return 0 (cannot exceed total sum)
 * 2. (totalSum + target) % 2 != 0 ===> Return 0 (subset sum must be integer)
 *
 * The problem is mathematically identical to Count Partitions with Given Difference!
 * ============================================================================
 */
public class TargetSum {

    // ========================================================================
    // Implementation 1: User's Space-Optimized 1D Solution
    // Time: O(n * requiredSum), Space: O(requiredSum)
    // ========================================================================
    public int findTargetSumWaysUser1D(int[] nums, int target) {
        int sum = 0;
        for (int num : nums) sum += num;

        if (Math.abs(target) > sum || (sum + target) % 2 != 0) {
            return 0;
        }

        int requiredSum = (sum + target) / 2;
        int[] dp = new int[requiredSum + 1];
        dp[0]++;
        if (nums[0] <= requiredSum) dp[nums[0]]++;

        for (int i = 1; i < nums.length; i++) {
            for (int j = requiredSum; j >= 0; j--) {
                int notPick = dp[j];
                int pick = 0;
                if (nums[i] <= j) pick = dp[j - nums[i]];
                dp[j] = pick + notPick;
            }
        }

        return dp[requiredSum];
    }

    // ========================================================================
    // Implementation 2: User's 2D DP Tabulation Solution
    // Time: O(n * requiredSum), Space: O(n * requiredSum)
    // ========================================================================
    public int findTargetSumWaysUser2D(int[] nums, int target) {
        int sum = 0;
        for (int num : nums) sum += num;

        if (Math.abs(target) > sum || (sum + target) % 2 != 0) {
            return 0;
        }

        int requiredSum = (sum + target) / 2;
        int[][] dp = new int[nums.length][requiredSum + 1];
        dp[0][0]++;
        if (nums[0] <= requiredSum) dp[0][nums[0]]++;

        for (int i = 1; i < nums.length; i++) {
            for (int j = 0; j <= requiredSum; j++) {
                int notPick = dp[i - 1][j];
                int pick = 0;
                if (nums[i] <= j) pick = dp[i - 1][j - nums[i]];
                dp[i][j] = pick + notPick;
            }
        }

        return dp[nums.length - 1][requiredSum];
    }

    // ========================================================================
    // Implementation 3: User's Top-Down Memoized Solution
    // Time: O(n * requiredSum), Space: O(n * requiredSum) + O(n) stack
    // ========================================================================
    public int findTargetSumWaysUserMemo(int[] nums, int target) {
        int sum = 0;
        for (int num : nums) sum += num;

        if (Math.abs(target) > sum || (sum + target) % 2 != 0) {
            return 0;
        }

        int requiredSum = (sum + target) / 2;
        int[][] dp = new int[nums.length][requiredSum + 1];
        for (int[] arr : dp) Arrays.fill(arr, -1);

        return findSumWays(nums.length - 1, requiredSum, nums, dp);
    }

    private int findSumWays(int index, int target, int[] nums, int[][] dp) {
        if (index == 0) {
            if (target == 0 && nums[0] == 0) return 2;
            if (target == 0 || nums[0] == target) return 1;
            return 0;
        }

        if (dp[index][target] != -1) return dp[index][target];

        int notPick = findSumWays(index - 1, target, nums, dp);
        int pick = 0;
        if (nums[index] <= target) {
            pick = findSumWays(index - 1, target - nums[index], nums, dp);
        }

        return dp[index][target] = notPick + pick;
    }

    // ========================================================================
    // Implementation 4: Pure Brute Force Recursion (+ / - branching)
    // Time: O(2^n), Space: O(n) recursion stack
    // ========================================================================
    public int findTargetSumWaysBruteForce(int[] nums, int target) {
        return bruteForceHelper(nums, 0, 0, target);
    }

    private int bruteForceHelper(int[] nums, int index, int currentSum, int target) {
        if (index == nums.length) {
            return (currentSum == target) ? 1 : 0;
        }
        int add = bruteForceHelper(nums, index + 1, currentSum + nums[index], target);
        int subtract = bruteForceHelper(nums, index + 1, currentSum - nums[index], target);
        return add + subtract;
    }

    // ========================================================================
    // Implementation 5: Canonical Compact 1D Space-Optimized Solution
    // Uses target = (sum - |target|) / 2 to guarantee minimal array size <= sum / 2
    // Time: O(n * requiredSum), Space: O(requiredSum)
    // ========================================================================
    public int findTargetSumWaysCanonical(int[] nums, int target) {
        int sum = 0;
        for (int num : nums) sum += num;

        if (Math.abs(target) > sum || (sum + target) % 2 != 0) {
            return 0;
        }

        // Bounding target to at most sum / 2 via symmetry:
        int requiredSum = (sum - Math.abs(target)) / 2;
        int[] dp = new int[requiredSum + 1];
        dp[0] = 1;

        for (int num : nums) {
            for (int j = requiredSum; j >= num; j--) {
                dp[j] += dp[j - num];
            }
        }

        return dp[requiredSum];
    }

    // ========================================================================
    // Visual Trace Helper: Step-by-Step State Transition Tracer
    // ========================================================================
    public int findTargetSumWaysWithTrace(int[] nums, int target) {
        System.out.println("  ================= VISUAL TRACE =================");
        System.out.println("  Input Array: " + Arrays.toString(nums));
        System.out.println("  Target: " + target);

        int sum = 0;
        for (int num : nums) sum += num;
        System.out.println("  Total Array Sum: " + sum);

        if (Math.abs(target) > sum) {
            System.out.println("  [Feasibility Check Failed] |target| > totalSum (" + Math.abs(target) + " > " + sum + "). Return 0.");
            return 0;
        }

        if ((sum + target) % 2 != 0) {
            System.out.println("  [Feasibility Check Failed] (totalSum + target) % 2 != 0 (" + (sum + target) + " is odd). Return 0.");
            return 0;
        }

        int requiredSum = (sum - Math.abs(target)) / 2;
        System.out.println("  Reduced Problem: Count subsets summing to (totalSum - |target|) / 2 = " + requiredSum);

        int[] dp = new int[requiredSum + 1];
        dp[0] = 1;
        System.out.println("  Initial DP Table (empty subset): " + Arrays.toString(dp));

        for (int i = 0; i < nums.length; i++) {
            int num = nums[i];
            System.out.println("  Processing element nums[" + i + "] = " + num + ":");
            for (int j = requiredSum; j >= num; j--) {
                int oldVal = dp[j];
                dp[j] += dp[j - num];
                if (dp[j - num] > 0) {
                    System.out.println("    dp[" + j + "] updated: " + oldVal + " + dp[" + (j - num) + "] (" + dp[j - num] + ") = " + dp[j]);
                }
            }
            System.out.println("    DP State after element " + num + ": " + Arrays.toString(dp));
        }

        System.out.println("  Final Ways for target " + target + " (subset sum " + requiredSum + "): " + dp[requiredSum]);
        System.out.println("  ================================================");
        return dp[requiredSum];
    }

    // ========================================================================
    // Comprehensive Test Suite & Runner
    // ========================================================================
    public static void main(String[] args) {
        TargetSum solver = new TargetSum();

        System.out.println("============================================================================");
        System.out.println("  TEST SUITE: LeetCode 494 - Target Sum (Knapsack DP-18 / DP-17)");
        System.out.println("============================================================================\n");

        // Run visual trace on classic example
        solver.findTargetSumWaysWithTrace(new int[]{1, 1, 1, 1, 1}, 3);
        System.out.println();

        TestCase[] testCases = new TestCase[]{
            new TestCase("Example 1: All 1s with target 3", new int[]{1, 1, 1, 1, 1}, 3, 5),
            new TestCase("Example 2: Single element match", new int[]{1}, 1, 1),
            new TestCase("Single element negative match (-1)", new int[]{1}, -1, 1),
            new TestCase("Single element mismatch", new int[]{1}, 2, 0),
            new TestCase("All zeros with target 0 (2^3 = 8 ways)", new int[]{0, 0, 0}, 0, 8),
            new TestCase("Zeros prefixing positive value", new int[]{0, 0, 0, 1}, 1, 8),
            new TestCase("Target equals negative total sum", new int[]{1, 2, 3}, -6, 1),
            new TestCase("Target equals positive total sum", new int[]{1, 2, 3}, 6, 1),
            new TestCase("Parity mismatch: sum+target is odd", new int[]{1, 2}, 2, 0),
            new TestCase("Target greater than total sum", new int[]{2, 3, 5}, 15, 0),
            new TestCase("Target smaller than negative total sum", new int[]{2, 3, 5}, -15, 0),
            new TestCase("Target 0 with mixed elements", new int[]{1, 2, 3, 4, 2}, 0, 4),
            new TestCase("Negative target with valid partitions", new int[]{2, 1, 1}, -2, 2),
            new TestCase("Larger array test (n=10)", new int[]{1, 1, 1, 1, 1, 1, 1, 1, 1, 1}, 2, 210)
        };

        int totalTests = testCases.length;
        int passedTests = 0;

        for (int i = 0; i < totalTests; i++) {
            TestCase tc = testCases[i];
            int resUser1D = solver.findTargetSumWaysUser1D(tc.nums, tc.target);
            int resUser2D = solver.findTargetSumWaysUser2D(tc.nums, tc.target);
            int resUserMemo = solver.findTargetSumWaysUserMemo(tc.nums, tc.target);
            int resCanonical = solver.findTargetSumWaysCanonical(tc.nums, tc.target);
            int resBrute = solver.findTargetSumWaysBruteForce(tc.nums, tc.target);

            boolean matchUser1D = (resUser1D == tc.expected);
            boolean matchUser2D = (resUser2D == tc.expected);
            boolean matchUserMemo = (resUserMemo == tc.expected);
            boolean matchCanonical = (resCanonical == tc.expected);
            boolean matchBrute = (resBrute == tc.expected);

            boolean allPass = matchUser1D && matchUser2D && matchUserMemo && matchCanonical && matchBrute;

            System.out.printf("Test %02d: %-42s | Expected: %-4d | Actual: %-4d | %s\n",
                (i + 1),
                tc.description,
                tc.expected,
                resUser1D,
                allPass ? "[PASS]" : "[FAIL]"
            );

            if (!allPass) {
                System.out.println("  Mismatch Breakdown:");
                System.out.println("    User 1D DP:    " + resUser1D + " (" + matchUser1D + ")");
                System.out.println("    User 2D DP:    " + resUser2D + " (" + matchUser2D + ")");
                System.out.println("    User Memo:     " + resUserMemo + " (" + matchUserMemo + ")");
                System.out.println("    Canonical 1D:  " + resCanonical + " (" + matchCanonical + ")");
                System.out.println("    Brute Force:   " + resBrute + " (" + matchBrute + ")");
            } else {
                passedTests++;
            }
        }

        System.out.println("\n----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%.1f%%)\n",
            passedTests, totalTests, (passedTests * 100.0) / totalTests);
        System.out.println("----------------------------------------------------------------------------");

        if (passedTests == totalTests) {
            System.out.println(">> ALL TEST CASES PASSED SUCCESSFULLY (100% PASS)!");
        } else {
            System.err.println(">> SOME TEST CASES FAILED!");
            System.exit(1);
        }
    }

    private static class TestCase {
        String description;
        int[] nums;
        int target;
        int expected;

        TestCase(String description, int[] nums, int target, int expected) {
            this.description = description;
            this.nums = nums;
            this.target = target;
            this.expected = expected;
        }
    }
}
