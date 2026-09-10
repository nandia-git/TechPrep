import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * Problem 05: House Robber (LeetCode 198 - Medium)
 * Pattern 01: 1D Dynamic Programming / Non-Adjacent State Transitions
 * ============================================================================
 *
 * Problem Statement:
 * You are a professional robber planning to rob houses along a street. Each house
 * has a certain amount of money stashed. Adjacent houses have security systems
 * connected, and it will automatically contact the police if two adjacent houses
 * were broken into on the same night.
 *
 * Given an integer array nums representing the amount of money of each house,
 * return the maximum amount of money you can rob tonight without alerting the police.
 *
 * Implementations included:
 * 1. robUser: User's Space-Optimized O(n) Time, O(1) Space
 * 2. robCleanSpaceOptimized: Canonical Interview-Ready O(n) Time, O(1) Space
 * 3. robTabulation: Bottom-Up Tabulation O(n) Time, O(n) Space
 * 4. robMemoization: Top-Down Memoization O(n) Time, O(n) Space
 * 5. robWithReconstruction: Returns max loot and prints actual houses robbed
 * 6. robWithTrace: Step-by-step visual decision tracer for interview demonstration
 * ============================================================================
 */
public class HouseRobber {

    // -------------------------------------------------------------------------
    // Approach 1: User's Space-Optimized Solution (O(n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    public static int robUser(int[] nums) {
        int n = nums.length;
        if (n == 1) return nums[0];

        int prev = 0;
        int prev2 = 0;
        if (n > 1) {
            prev = Math.max(nums[0], nums[1]);
            prev2 = nums[0];
        }

        if (n == 1) return nums[0];
        if (n == 2) return Math.max(nums[0], nums[1]);

        for (int i = 2; i < n; i++) {
            int curr = Math.max(nums[i] + prev2, prev);
            prev2 = prev;
            prev = curr;
        }

        return prev;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical Space-Optimized (O(n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    // Minimalist rolling variables pattern without redundant branch guards.
    // prev1 = dp[i-1] (max loot up to previous house)
    // prev2 = dp[i-2] (max loot up to two houses back)
    public static int robCleanSpaceOptimized(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        if (nums.length == 1) return nums[0];

        int prev2 = nums[0];
        int prev1 = Math.max(nums[0], nums[1]);

        for (int i = 2; i < nums.length; i++) {
            int curr = Math.max(prev1, nums[i] + prev2);
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    // -------------------------------------------------------------------------
    // Approach 3: Bottom-Up Tabulation (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    // dp[i] = maximum loot obtainable from houses 0..i
    // Transition: dp[i] = max(dp[i-1], nums[i] + dp[i-2])
    public static int robTabulation(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        if (n == 1) return nums[0];

        int[] dp = new int[n];
        dp[0] = nums[0];
        dp[1] = Math.max(nums[0], nums[1]);

        for (int i = 2; i < n; i++) {
            dp[i] = Math.max(dp[i - 1], nums[i] + dp[i - 2]);
        }

        return dp[n - 1];
    }

    // -------------------------------------------------------------------------
    // Approach 4: Top-Down Memoization (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    public static int robMemoization(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        int[] memo = new int[n];
        Arrays.fill(memo, -1);
        return solveMemo(n - 1, nums, memo);
    }

    private static int solveMemo(int idx, int[] nums, int[] memo) {
        if (idx == 0) return nums[0];
        if (idx == 1) return Math.max(nums[0], nums[1]);
        if (memo[idx] != -1) return memo[idx];

        int robCurrent = nums[idx] + solveMemo(idx - 2, nums, memo);
        int skipCurrent = solveMemo(idx - 1, nums, memo);

        return memo[idx] = Math.max(robCurrent, skipCurrent);
    }

    // -------------------------------------------------------------------------
    // Approach 5: Backtracking / Solution Reconstruction (Which houses were robbed?)
    // -------------------------------------------------------------------------
    public static class RobResult {
        public final int maxLoot;
        public final List<Integer> housesRobbed;

        public RobResult(int maxLoot, List<Integer> housesRobbed) {
            this.maxLoot = maxLoot;
            this.housesRobbed = housesRobbed;
        }
    }

    public static RobResult robWithReconstruction(int[] nums) {
        if (nums == null || nums.length == 0) return new RobResult(0, new ArrayList<>());
        int n = nums.length;
        if (n == 1) {
            List<Integer> list = new ArrayList<>();
            list.add(0);
            return new RobResult(nums[0], list);
        }

        int[] dp = new int[n];
        dp[0] = nums[0];
        dp[1] = Math.max(nums[0], nums[1]);

        for (int i = 2; i < n; i++) {
            dp[i] = Math.max(dp[i - 1], nums[i] + dp[i - 2]);
        }

        // Reconstruct backward from house n - 1
        List<Integer> houses = new ArrayList<>();
        int curr = n - 1;
        while (curr >= 0) {
            if (curr == 0) {
                houses.add(0, 0);
                break;
            } else if (curr == 1) {
                if (dp[1] == nums[1]) {
                    houses.add(0, 1);
                } else {
                    houses.add(0, 0);
                }
                break;
            } else {
                // Did we rob house curr?
                if (dp[curr] == nums[curr] + dp[curr - 2]) {
                    houses.add(0, curr);
                    curr -= 2; // Jump back 2 houses because curr - 1 was skipped
                } else {
                    curr -= 1; // Skipped curr, came from curr - 1
                }
            }
        }

        return new RobResult(dp[n - 1], houses);
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper: Step-by-Step Decision Walkthrough
    // -------------------------------------------------------------------------
    public static void robWithTrace(int[] nums) {
        System.out.println("\n----------------------------------------------------------------------------");
        System.out.println("  TRACE WALKTHROUGH FOR: " + Arrays.toString(nums));
        System.out.println("----------------------------------------------------------------------------");

        if (nums == null || nums.length == 0) {
            System.out.println("Empty street -> Max Loot = 0");
            return;
        }

        int n = nums.length;
        if (n == 1) {
            System.out.printf("Single house [0] with value $%d -> Rob house 0. Total = $%d%n", nums[0], nums[0]);
            return;
        }

        int prev2 = nums[0];
        int prev1 = Math.max(nums[0], nums[1]);

        System.out.printf("[Base Case i=0] House 0 ($%d)                 -> dp[0] = $%d%n", nums[0], prev2);
        System.out.printf("[Base Case i=1] House 1 ($%d) vs House 0 ($%d) -> dp[1] = $%d (%s)%n",
                nums[1], nums[0], prev1, nums[1] > nums[0] ? "Rob House 1" : "Rob House 0");

        for (int i = 2; i < n; i++) {
            int robOption = nums[i] + prev2;
            int skipOption = prev1;
            int curr = Math.max(robOption, skipOption);

            String choice = (robOption > skipOption)
                    ? String.format("ROB House %d ($%d + prev2=$%d = $%d)", i, nums[i], prev2, robOption)
                    : String.format("SKIP House %d (keep prev1=$%d >= $%d)", i, prev1, robOption);

            System.out.printf("[Step i=%2d] Value: $%3d | Option Rob: $%3d | Option Skip: $%3d -> %s | dp[%d] = $%d%n",
                    i, nums[i], robOption, skipOption, choice, i, curr);

            prev2 = prev1;
            prev1 = curr;
        }

        RobResult result = robWithReconstruction(nums);
        System.out.printf("==> Final Max Stolen Loot: $%d%n", prev1);
        System.out.printf("==> Optimal Houses Robbed (0-indexed): %s (Values: ", result.housesRobbed);
        for (int idx : result.housesRobbed) {
            System.out.print("$" + nums[idx] + " ");
        }
        System.out.println(")\n");
    }

    // -------------------------------------------------------------------------
    // Test Harness & Runner
    // -------------------------------------------------------------------------
    static class TestCase {
        String name;
        int[] nums;
        int expected;

        TestCase(String name, int[] nums, int expected) {
            this.name = name;
            this.nums = nums;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 05: House Robber (LeetCode 198 - Medium)");
        System.out.println(" Verification Test Suite across All Paradigms");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. LeetCode Example 1: Alternate picks [1, 2, 3, 1] -> 1 + 3 = 4
            new TestCase("LC Example 1: [1, 2, 3, 1]", new int[]{1, 2, 3, 1}, 4),

            // 2. LeetCode Example 2: [2, 7, 9, 3, 1] -> 2 + 9 + 1 = 12
            new TestCase("LC Example 2: [2, 7, 9, 3, 1]", new int[]{2, 7, 9, 3, 1}, 12),

            // 3. Single house
            new TestCase("Single House (n = 1): [10]", new int[]{10}, 10),

            // 4. Two houses: First house has higher loot
            new TestCase("Two Houses (First Larger): [50, 20]", new int[]{50, 20}, 50),

            // 5. Two houses: Second house has higher loot
            new TestCase("Two Houses (Second Larger): [20, 50]", new int[]{20, 50}, 50),

            // 6. All zeroes in houses
            new TestCase("All Zeroes: [0, 0, 0, 0]", new int[]{0, 0, 0, 0}, 0),

            // 7. Alternating spikes: [10, 1, 10, 1, 10] -> 10 + 10 + 10 = 30
            new TestCase("Alternating Spikes: [10, 1, 10, 1, 10]", new int[]{10, 1, 10, 1, 10}, 30),

            // 8. Massive middle hurdle: [1, 1000, 1] -> 1000
            new TestCase("Massive Middle House: [1, 1000, 1]", new int[]{1, 1000, 1}, 1000),

            // 9. Skip two consecutive houses: [2, 1, 1, 2] -> rob house 0 & 3 = 4
            new TestCase("Double Skip Trap: [2, 1, 1, 2]", new int[]{2, 1, 1, 2}, 4),

            // 10. Strictly increasing: [1, 2, 3, 4, 5, 6] -> 2 + 4 + 6 = 12
            new TestCase("Strictly Increasing: [1, 2, 3, 4, 5, 6]", new int[]{1, 2, 3, 4, 5, 6}, 12),

            // 11. Strictly decreasing: [6, 5, 4, 3, 2, 1] -> 6 + 4 + 2 = 12
            new TestCase("Strictly Decreasing: [6, 5, 4, 3, 2, 1]", new int[]{6, 5, 4, 3, 2, 1}, 12),

            // 12. Uniform equal values: [5, 5, 5, 5, 5] -> indices 0, 2, 4 = 15
            new TestCase("All Equal Values: [5, 5, 5, 5, 5]", new int[]{5, 5, 5, 5, 5}, 15),

            // 13. High-frequency alternations with single tie-breakers: [4, 1, 2, 7, 5, 3, 1] -> 4 + 7 + 3 = 14
            new TestCase("Complex Irregular: [4, 1, 2, 7, 5, 3, 1]", new int[]{4, 1, 2, 7, 5, 3, 1}, 14),

            // 14. Large array stress test (100 houses)
            buildLargeTestCase()
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            int userRes = robUser(tc.nums);
            int cleanRes = robCleanSpaceOptimized(tc.nums);
            int tabRes = robTabulation(tc.nums);
            int memoRes = robMemoization(tc.nums);
            RobResult reconRes = robWithReconstruction(tc.nums);

            boolean passUser = (userRes == tc.expected);
            boolean passClean = (cleanRes == tc.expected);
            boolean passTab = (tabRes == tc.expected);
            boolean passMemo = (memoRes == tc.expected);
            boolean passRecon = (reconRes.maxLoot == tc.expected);

            boolean pass = passUser && passClean && passTab && passMemo && passRecon;

            if (pass) {
                passed++;
                System.out.printf("Test %2d: [PASS] %-42s => Result: %d%n", (i + 1), tc.name, userRes);
            } else {
                failed++;
                System.out.printf("Test %2d: [FAIL] %-42s => Expected: %d, Got: User=%d, Clean=%d, Tab=%d, Memo=%d, Recon=%d%n",
                        (i + 1), tc.name, tc.expected, userRes, cleanRes, tabRes, memoRes, reconRes.maxLoot);
            }
        }

        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%s)%n", passed, tests.length,
                failed == 0 ? "100% PASS - ALL IMPLEMENTATIONS VERIFIED" : "FAILURES DETECTED");
        System.out.println("============================================================================");

        // Visual traces for demonstration
        robWithTrace(new int[]{2, 7, 9, 3, 1});
        robWithTrace(new int[]{2, 1, 1, 2});
    }

    private static TestCase buildLargeTestCase() {
        int n = 100;
        int[] arr = new int[n];
        // Alternating 10 and 2 -> best is all 10s at even indices: 50 * 10 = 500
        for (int i = 0; i < n; i++) {
            arr[i] = (i % 2 == 0) ? 10 : 2;
        }
        return new TestCase("Large Array: 100 alternating houses (10 and 2)", arr, 500);
    }
}
