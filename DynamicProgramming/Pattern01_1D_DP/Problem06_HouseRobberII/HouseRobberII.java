import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * ============================================================================
 * Problem 06: House Robber II (LeetCode 213 - Medium)
 * Pattern 01: 1D Dynamic Programming / Circular Subproblem Reduction
 * ============================================================================
 *
 * Problem Statement:
 * You are a professional robber planning to rob houses along a street. Each house
 * has a certain amount of money stashed. All houses at this place are arranged in a
 * circle. That means the first house is the neighbor of the last one.
 *
 * Adjacent houses have security systems connected, and it will automatically
 * contact the police if two adjacent houses were broken into on the same night.
 *
 * Given an integer array nums representing the amount of money of each house,
 * return the maximum amount of money you can rob tonight without alerting the police.
 *
 * Implementations included:
 * 1. robUserTabulation: User's Sol 3 - Unified Dual-State Tabulation O(n) Time, O(n) Space
 * 2. robUserMemoization: User's Sol 2 - Top-Down Dual-State Memoization O(n) Time, O(n) Space
 * 3. robUserRecursion: User's Sol 1 - Dual-State Recursion (tested on n <= 20)
 * 4. robDualStateSpaceOptimized: User's Dual-State logic optimized to O(1) Space (4 rolling vars)
 * 5. robCanonicalTwoPass: Canonical Interview Standard O(n) Time, O(1) Space (2-Pass Linear)
 * 6. robWithReconstruction: Returns max loot, winning circular partition, and houses robbed
 * 7. robWithTrace: Step-by-step visual trace comparing both linear ranges
 * ============================================================================
 */
public class HouseRobberII {

    // -------------------------------------------------------------------------
    // Approach 1: User's Sol 3 - Unified Dual-State Tabulation (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    // Tracks state: dp[idx][1] = house 0 allowed, dp[idx][0] = house 0 forbidden.
    // At idx == n - 1, robbing forces house 0 to be excluded: nums[n-1] + dp[n-3][0].
    public static int robUserTabulation(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;

        int[][] dp = new int[n][2];

        // Base case: idx = 0
        dp[0][1] = nums[0]; // canPickZero = true
        dp[0][0] = 0;       // canPickZero = false

        if (n == 1) {
            return dp[0][1];
        }

        // Base case: idx = 1
        dp[1][1] = Math.max(nums[0], nums[1]);
        dp[1][0] = nums[1];

        for (int idx = 2; idx < n; idx++) {
            // Case 1: Do not pick current house
            int notPickTrue = dp[idx - 1][1];
            int notPickFalse = dp[idx - 1][0];

            // Case 2: Pick current house
            int pickTrue;
            int pickFalse;

            if (idx == n - 1) {
                // Picking last house means house 0 cannot be picked
                pickTrue = nums[idx] + dp[idx - 2][0];
                pickFalse = nums[idx] + dp[idx - 2][0];
            } else {
                pickTrue = nums[idx] + dp[idx - 2][1];
                pickFalse = nums[idx] + dp[idx - 2][0];
            }

            dp[idx][1] = Math.max(notPickTrue, pickTrue);
            dp[idx][0] = Math.max(notPickFalse, pickFalse);
        }

        return dp[n - 1][1];
    }

    // -------------------------------------------------------------------------
    // Approach 2: User's Sol 2 - Top-Down Memoization (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    public static int robUserMemoization(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        if (n == 1) return nums[0];

        int[][] dp = new int[n][2];
        for (int[] row : dp) {
            Arrays.fill(row, -1);
        }

        return memoHelper(n - 1, nums, true, dp);
    }

    private static int memoHelper(int idx, int[] nums, boolean canPickZero, int[][] dp) {
        if (idx == 0) {
            return canPickZero ? nums[0] : 0;
        }
        if (idx == 1) {
            return canPickZero ? Math.max(nums[0], nums[1]) : nums[1];
        }

        int state = canPickZero ? 1 : 0;
        if (dp[idx][state] != -1) {
            return dp[idx][state];
        }

        // Choice 1: Don't rob current house
        int notPick = memoHelper(idx - 1, nums, canPickZero, dp);

        // Choice 2: Rob current house
        int pick;
        if (idx == nums.length - 1) {
            // Robbing last house forces house 0 to be excluded
            pick = nums[idx] + memoHelper(idx - 2, nums, false, dp);
        } else {
            pick = nums[idx] + memoHelper(idx - 2, nums, canPickZero, dp);
        }

        return dp[idx][state] = Math.max(notPick, pick);
    }

    // -------------------------------------------------------------------------
    // Approach 3: User's Sol 1 - Pure Recursion (O(2^n) Time, O(n) Stack)
    // -------------------------------------------------------------------------
    public static int robUserRecursion(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        return recurseHelper(nums.length - 1, nums, true);
    }

    private static int recurseHelper(int idx, int[] nums, boolean canPickZero) {
        if (idx == 0 && canPickZero) return nums[0];
        if (idx == 0 && !canPickZero) return 0;
        if (idx == 1 && canPickZero) return Math.max(nums[0], nums[1]);
        if (idx == 1 && !canPickZero) return nums[1];

        int notPick = recurseHelper(idx - 1, nums, canPickZero);
        int pick = (idx == nums.length - 1)
                ? (nums[idx] + recurseHelper(idx - 2, nums, false))
                : (nums[idx] + recurseHelper(idx - 2, nums, canPickZero));

        return Math.max(notPick, pick);
    }

    // -------------------------------------------------------------------------
    // Approach 4: User's Dual-State Space-Optimized (O(n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    // Compresses the user's 2D DP table into 4 rolling variables.
    public static int robDualStateSpaceOptimized(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        if (n == 1) return nums[0];
        if (n == 2) return Math.max(nums[0], nums[1]);

        int prev2True = nums[0];
        int prev2False = 0;
        int prev1True = Math.max(nums[0], nums[1]);
        int prev1False = nums[1];

        for (int idx = 2; idx < n; idx++) {
            int pickTrue = (idx == n - 1) ? (nums[idx] + prev2False) : (nums[idx] + prev2True);
            int pickFalse = nums[idx] + prev2False;

            int currTrue = Math.max(prev1True, pickTrue);
            int currFalse = Math.max(prev1False, pickFalse);

            prev2True = prev1True;
            prev2False = prev1False;
            prev1True = currTrue;
            prev1False = currFalse;
        }

        return prev1True;
    }

    // -------------------------------------------------------------------------
    // Approach 5: Canonical Interview Standard - Two-Pass Linear (O(n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    // Breaks the circle into two linear subproblems:
    // Case A: Rob houses [0 .. n-2] (House n-1 is skipped)
    // Case B: Rob houses [1 .. n-1] (House 0 is skipped)
    public static int robCanonicalTwoPass(int[] nums) {
        if (nums == null || nums.length == 0) return 0;
        int n = nums.length;
        if (n == 1) return nums[0];
        if (n == 2) return Math.max(nums[0], nums[1]);

        return Math.max(robLinear(nums, 0, n - 2), robLinear(nums, 1, n - 1));
    }

    private static int robLinear(int[] nums, int start, int end) {
        int prev2 = 0;
        int prev1 = 0;

        for (int i = start; i <= end; i++) {
            int curr = Math.max(prev1, nums[i] + prev2);
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    // -------------------------------------------------------------------------
    // Approach 6: Full Reconstruction - Path Backtracker
    // -------------------------------------------------------------------------
    public static class RobResult {
        public int maxLoot;
        public String rangeChosen;
        public List<Integer> housesRobbed;

        public RobResult(int maxLoot, String rangeChosen, List<Integer> housesRobbed) {
            this.maxLoot = maxLoot;
            this.rangeChosen = rangeChosen;
            this.housesRobbed = housesRobbed;
        }
    }

    public static RobResult robWithReconstruction(int[] nums) {
        if (nums == null || nums.length == 0) {
            return new RobResult(0, "Empty", Collections.emptyList());
        }
        int n = nums.length;
        if (n == 1) {
            return new RobResult(nums[0], "[0 .. 0]", List.of(0));
        }
        if (n == 2) {
            int bestIdx = nums[0] >= nums[1] ? 0 : 1;
            return new RobResult(nums[bestIdx], bestIdx == 0 ? "[0 .. 0]" : "[1 .. 1]", List.of(bestIdx));
        }

        RobRangeResult resA = reconstructRange(nums, 0, n - 2);
        RobRangeResult resB = reconstructRange(nums, 1, n - 1);

        if (resA.maxLoot >= resB.maxLoot) {
            return new RobResult(resA.maxLoot, String.format("Range [0 .. %d] (House %d locked out)", n - 2, n - 1), resA.houses);
        } else {
            return new RobResult(resB.maxLoot, String.format("Range [1 .. %d] (House 0 locked out)", n - 1), resB.houses);
        }
    }

    private static class RobRangeResult {
        int maxLoot;
        List<Integer> houses;

        RobRangeResult(int maxLoot, List<Integer> houses) {
            this.maxLoot = maxLoot;
            this.houses = houses;
        }
    }

    private static RobRangeResult reconstructRange(int[] nums, int start, int end) {
        int len = end - start + 1;
        if (len <= 0) return new RobRangeResult(0, Collections.emptyList());

        int[] dp = new int[len];
        dp[0] = nums[start];
        if (len > 1) {
            dp[1] = Math.max(nums[start], nums[start + 1]);
        }

        for (int i = 2; i < len; i++) {
            dp[i] = Math.max(dp[i - 1], nums[start + i] + dp[i - 2]);
        }

        // Backtrack to recover chosen houses
        List<Integer> houses = new ArrayList<>();
        int curr = len - 1;
        while (curr >= 0) {
            if (curr == 0) {
                houses.add(start);
                break;
            } else if (curr == 1) {
                if (nums[start + 1] > nums[start]) {
                    houses.add(start + 1);
                } else {
                    houses.add(start);
                }
                break;
            } else {
                if (dp[curr] == nums[start + curr] + dp[curr - 2]) {
                    houses.add(start + curr);
                    curr -= 2;
                } else {
                    curr -= 1;
                }
            }
        }
        Collections.reverse(houses);
        return new RobRangeResult(dp[len - 1], houses);
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper for Interview Demonstrations
    // -------------------------------------------------------------------------
    public static void robWithTrace(int[] nums) {
        int n = nums.length;
        System.out.println("============================================================================");
        System.out.printf("VISUAL CIRCULAR TRACE: nums = %s (n = %d)%n", Arrays.toString(nums), n);
        System.out.println("============================================================================");

        if (n == 1) {
            System.out.printf("Single house: rob house 0 -> Loot = $%d%n%n", nums[0]);
            return;
        }
        if (n == 2) {
            System.out.printf("Two houses in cycle: rob max(house 0, house 1) -> max(%d, %d) = $%d%n%n",
                    nums[0], nums[1], Math.max(nums[0], nums[1]));
            return;
        }

        System.out.println("Circular Conflict: House 0 and House " + (n - 1) + " are adjacent neighbors!");
        System.out.println("Mutually exclusive partition into two linear subproblems:");
        System.out.printf("  Subproblem A: Ignore House %d -> solve linear range [0 .. %d]%n", n - 1, n - 2);
        System.out.printf("  Subproblem B: Ignore House 0 -> solve linear range [1 .. %d]%n", n - 1);
        System.out.println("----------------------------------------------------------------------------");

        System.out.printf("--- Subproblem A: Range [0 .. %d] ---%n", n - 2);
        int prev2A = 0, prev1A = 0;
        for (int i = 0; i <= n - 2; i++) {
            int curr = Math.max(prev1A, nums[i] + prev2A);
            System.out.printf("  [Step i=%d ($%3d)] Rob: %3d + %3d = %3d | Skip: %3d -> dp = %3d%n",
                    i, nums[i], nums[i], prev2A, nums[i] + prev2A, prev1A, curr);
            prev2A = prev1A;
            prev1A = curr;
        }
        System.out.printf("  => Subproblem A Result: $%d%n%n", prev1A);

        System.out.printf("--- Subproblem B: Range [1 .. %d] ---%n", n - 1);
        int prev2B = 0, prev1B = 0;
        for (int i = 1; i <= n - 1; i++) {
            int curr = Math.max(prev1B, nums[i] + prev2B);
            System.out.printf("  [Step i=%d ($%3d)] Rob: %3d + %3d = %3d | Skip: %3d -> dp = %3d%n",
                    i, nums[i], nums[i], prev2B, nums[i] + prev2B, prev1B, curr);
            prev2B = prev1B;
            prev1B = curr;
        }
        System.out.printf("  => Subproblem B Result: $%d%n%n", prev1B);

        RobResult recon = robWithReconstruction(nums);
        System.out.printf("FINAL OUTCOME: max(Subproblem A=$%d, Subproblem B=$%d) = $%d%n",
                prev1A, prev1B, recon.maxLoot);
        System.out.printf("Selected Partition: %s%n", recon.rangeChosen);
        System.out.printf("Optimal Houses Robbed: %s (Values: ", recon.housesRobbed);
        for (int idx : recon.housesRobbed) {
            System.out.print("$" + nums[idx] + " ");
        }
        System.out.println(")\n");
    }

    // -------------------------------------------------------------------------
    // Test Harness & Verification Suite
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
        System.out.println(" Problem 06: House Robber II (LeetCode 213 - Medium)");
        System.out.println(" Verification Test Suite Across All Paradigms");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. LeetCode Example 1: [2, 3, 2] -> 3 (Rob house 1; houses 0 & 2 are neighbors)
            new TestCase("LC Ex 1: Triangle [2, 3, 2]", new int[]{2, 3, 2}, 3),

            // 2. LeetCode Example 2: [1, 2, 3, 1] -> 4 (Rob house 0 & 2 = 4)
            new TestCase("LC Ex 2: Alternate [1, 2, 3, 1]", new int[]{1, 2, 3, 1}, 4),

            // 3. LeetCode Example 3: [1, 2, 3] -> 3 (Rob house 2)
            new TestCase("LC Ex 3: Increasing [1, 2, 3]", new int[]{1, 2, 3}, 3),

            // 4. Single House (n = 1)
            new TestCase("Single House: [10]", new int[]{10}, 10),

            // 5. Two Houses (n = 2): First larger
            new TestCase("Two Houses (First Larger): [50, 20]", new int[]{50, 20}, 50),

            // 6. Two Houses (n = 2): Second larger
            new TestCase("Two Houses (Second Larger): [20, 50]", new int[]{20, 50}, 50),

            // 7. Circular Endpoints Dilemma: [100, 1, 1, 100]
            // Linear HR1 would take 0 & 3 = 200, but in circle 0 & 3 are adjacent!
            // Best is {0, 2} = 101 or {1, 3} = 101.
            new TestCase("Circular Endpoints Dilemma: [100, 1, 1, 100]", new int[]{100, 1, 1, 100}, 101),

            // 8. Double Skip Trap in Circle: [2, 1, 1, 2]
            // Linear gives 4 (0 & 3). In circle, 0 and 3 are adjacent! Best is {0, 2} = 3 or {1, 3} = 3.
            new TestCase("Circular Double Skip: [2, 1, 1, 2]", new int[]{2, 1, 1, 2}, 3),

            // 9. All Zeroes
            new TestCase("All Zeroes: [0, 0, 0, 0]", new int[]{0, 0, 0, 0}, 0),

            // 10. Odd Circle Uniform: [4, 4, 4, 4, 4] -> can pick at most 2 houses = 8
            new TestCase("Odd Circle Uniform: [4, 4, 4, 4, 4]", new int[]{4, 4, 4, 4, 4}, 8),

            // 11. Even Circle Uniform: [4, 4, 4, 4] -> can pick at most 2 houses = 8
            new TestCase("Even Circle Uniform: [4, 4, 4, 4]", new int[]{4, 4, 4, 4}, 8),

            // 12. Asymmetric Spikes: [1, 3, 1, 3, 100] -> Rob {4, 1} = 103
            new TestCase("Asymmetric Spikes: [1, 3, 1, 3, 100]", new int[]{1, 3, 1, 3, 100}, 103),

            // 13. High-Value Center Surrounded: [200, 3, 140, 20, 10]
            // Subproblem A [200, 3, 140, 20]: 200 + 140 = 340
            // Subproblem B [3, 140, 20, 10]: 140 + 10 = 150 -> Max = 340
            new TestCase("High-Value Head & Center: [200, 3, 140, 20, 10]", new int[]{200, 3, 140, 20, 10}, 340),

            // 14. Strictly Decreasing: [6, 5, 4, 3, 2, 1]
            // Subproblem A [6, 5, 4, 3, 2] -> 6 + 4 + 2 = 12
            // Subproblem B [5, 4, 3, 2, 1] -> 5 + 3 + 1 = 9 -> Max = 12
            new TestCase("Strictly Decreasing: [6, 5, 4, 3, 2, 1]", new int[]{6, 5, 4, 3, 2, 1}, 12),

            // 15. Large Array Stress Test (100 houses in circle)
            buildLargeTestCase()
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            int userTabRes = robUserTabulation(tc.nums);
            int userMemoRes = robUserMemoization(tc.nums);
            int dualOptRes = robDualStateSpaceOptimized(tc.nums);
            int canonRes = robCanonicalTwoPass(tc.nums);
            RobResult reconRes = robWithReconstruction(tc.nums);

            boolean passUserTab = (userTabRes == tc.expected);
            boolean passUserMemo = (userMemoRes == tc.expected);
            boolean passDualOpt = (dualOptRes == tc.expected);
            boolean passCanon = (canonRes == tc.expected);
            boolean passRecon = (reconRes.maxLoot == tc.expected);

            boolean passRecurse = true;
            if (tc.nums.length <= 20) {
                int recurseRes = robUserRecursion(tc.nums);
                passRecurse = (recurseRes == tc.expected);
            }

            boolean allPass = passUserTab && passUserMemo && passDualOpt && passCanon && passRecon && passRecurse;

            if (allPass) {
                passed++;
                System.out.printf("Test %2d: [PASS] %-45s => Result: %d%n", (i + 1), tc.name, canonRes);
            } else {
                failed++;
                System.out.printf("Test %2d: [FAIL] %-45s => Expected: %d, Got: Tab=%d, Memo=%d, DualOpt=%d, Canon=%d, Recon=%d%n",
                        (i + 1), tc.name, tc.expected, userTabRes, userMemoRes, dualOptRes, canonRes, reconRes.maxLoot);
            }
        }

        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%s)%n", passed, tests.length,
                failed == 0 ? "100% PASS - ALL IMPLEMENTATIONS VERIFIED" : "FAILURES DETECTED");
        System.out.println("============================================================================");

        // Visual traces for demonstration
        robWithTrace(new int[]{2, 3, 2});
        robWithTrace(new int[]{1, 2, 3, 1});
        robWithTrace(new int[]{100, 1, 1, 100});
    }

    private static TestCase buildLargeTestCase() {
        int n = 100;
        int[] arr = new int[n];
        // Alternating 10 and 2 on an even circle:
        // Indices: 0..99. Since n = 100 is even:
        // Range [0 .. 98]: indices 0, 2, 4, ..., 98 (50 houses with value 10)
        // Range [1 .. 99]: indices 1, 3, ..., 99 (50 houses with value 2)
        // Max loot = 50 * 10 = 500
        for (int i = 0; i < n; i++) {
            arr[i] = (i % 2 == 0) ? 10 : 2;
        }
        return new TestCase("Large Array: 100 alternating houses (10 and 2)", arr, 500);
    }
}
