import java.util.Arrays;

/**
 * ============================================================================
 * Problem 02: Frog Jump (GeeksforGeeks / AtCoder Educational DP - Frog 1)
 * Pattern 01: 1D Dynamic Programming / Linear Recurrence with Cost
 * ============================================================================
 *
 * A frog is on stone 0 and wants to reach stone n - 1.
 * From stone i, it can jump to stone i + 1 with cost |height[i] - height[i + 1]|
 * or to stone i + 2 with cost |height[i] - height[i + 2]|.
 * Return the minimum total energy cost to reach stone n - 1.
 *
 * Implementations included:
 * 1. frogJumpUser: User's Space-Optimized O(n) Time, O(1) Space
 * 2. frogJumpTabulation: Bottom-Up Tabulation O(n) Time, O(n) Space
 * 3. frogJumpMemo: Top-Down Memoization O(n) Time, O(n) Space
 * 4. frogJumpKSteps: Generalized to k jumps O(n * k) Time, O(k) Space
 * 5. frogJumpWithTrace: Step-by-step visual decision tracer
 * ============================================================================
 */
public class FrogJump {

    // -------------------------------------------------------------------------
    // Approach 1: User's Space-Optimized Solution (O(n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    public static int frogJumpUser(int[] height) {
        if (height == null || height.length <= 1) return 0;
        int n = height.length;

        int prev = 0;  // cost to reach i - 1
        int prev2 = 0; // cost to reach i - 2

        for (int i = 1; i < n; i++) {
            int jumpOne = prev + Math.abs(height[i] - height[i - 1]);
            int jumpTwo = Integer.MAX_VALUE;

            if (i > 1) {
                jumpTwo = prev2 + Math.abs(height[i] - height[i - 2]);
            }

            int cur_i = Math.min(jumpOne, jumpTwo);
            prev2 = prev;
            prev = cur_i;
        }

        return prev;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Bottom-Up Tabulation (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    public static int frogJumpTabulation(int[] height) {
        if (height == null || height.length <= 1) return 0;
        int n = height.length;
        int[] dp = new int[n];
        dp[0] = 0;

        for (int i = 1; i < n; i++) {
            int jumpOne = dp[i - 1] + Math.abs(height[i] - height[i - 1]);
            int jumpTwo = Integer.MAX_VALUE;

            if (i > 1) {
                jumpTwo = dp[i - 2] + Math.abs(height[i] - height[i - 2]);
            }

            dp[i] = Math.min(jumpOne, jumpTwo);
        }

        return dp[n - 1];
    }

    // -------------------------------------------------------------------------
    // Approach 3: Top-Down Memoization (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    public static int frogJumpMemo(int[] height) {
        if (height == null || height.length <= 1) return 0;
        int n = height.length;
        int[] memo = new int[n];
        Arrays.fill(memo, -1);
        return solveMemo(n - 1, height, memo);
    }

    private static int solveMemo(int i, int[] height, int[] memo) {
        if (i == 0) return 0;
        if (memo[i] != -1) return memo[i];

        int jumpOne = solveMemo(i - 1, height, memo) + Math.abs(height[i] - height[i - 1]);
        int jumpTwo = Integer.MAX_VALUE;

        if (i > 1) {
            jumpTwo = solveMemo(i - 2, height, memo) + Math.abs(height[i] - height[i - 2]);
        }

        return memo[i] = Math.min(jumpOne, jumpTwo);
    }

    // -------------------------------------------------------------------------
    // Approach 4: Follow-up — Generalized to k Steps (O(n * k) Time, O(n) Space)
    // -------------------------------------------------------------------------
    public static int frogJumpKSteps(int[] height, int k) {
        if (height == null || height.length <= 1) return 0;
        int n = height.length;
        int[] dp = new int[n];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;

        for (int i = 1; i < n; i++) {
            for (int j = 1; j <= k && i - j >= 0; j++) {
                dp[i] = Math.min(dp[i], dp[i - j] + Math.abs(height[i] - height[i - j]));
            }
        }

        return dp[n - 1];
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static int frogJumpWithTrace(int[] height) {
        System.out.printf("%n  === TRACE: Frog Jump on Heights %s ===%n", Arrays.toString(height));
        if (height == null || height.length <= 1) {
            System.out.println("  Base case: 0 energy needed.");
            return 0;
        }

        int n = height.length;
        int prev = 0, prev2 = 0;

        for (int i = 1; i < n; i++) {
            int jumpOne = prev + Math.abs(height[i] - height[i - 1]);
            int jumpTwo = Integer.MAX_VALUE;

            if (i > 1) {
                jumpTwo = prev2 + Math.abs(height[i] - height[i - 2]);
            }

            int curr = Math.min(jumpOne, jumpTwo);
            System.out.printf("  Stone %d (Height %3d): 1-Step = %2d + |%d - %d| = %3d | 2-Step = %s => Min Energy = %3d%n",
                    i, height[i], prev, height[i], height[i - 1], jumpOne,
                    (i > 1) ? String.format("%2d + |%d - %d| = %3d", prev2, height[i], height[i - 2], jumpTwo) : "       N/A       ",
                    curr);

            prev2 = prev;
            prev = curr;
        }

        System.out.printf("  --> Minimum Total Energy: %d%n", prev);
        return prev;
    }

    // -------------------------------------------------------------------------
    // Test Harness & Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 02: Frog Jump (GeeksforGeeks / AtCoder Frog 1)");
        System.out.println(" Verification Test Suite & Greedy Failure Audit");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. User's Main Example
            new TestCase("User's Example: [30, 10, 60, 10, 60, 50]",
                new int[]{30, 10, 60, 10, 60, 50}, 40),

            // 2. Greedy Failure Counterexample: Greedy gives 80, DP gives 60
            new TestCase("Greedy Trap Counterexample: [30, 20, 50, 90]",
                new int[]{30, 20, 50, 90}, 60),

            // 3. Single stone
            new TestCase("Single stone (n = 1)",
                new int[]{10}, 0),

            // 4. Two stones
            new TestCase("Two stones: [10, 30]",
                new int[]{10, 30}, 20),

            // 5. Flat heights (zero energy)
            new TestCase("Flat heights: [10, 10, 10, 10]",
                new int[]{10, 10, 10, 10}, 0),

            // 6. Strictly increasing
            new TestCase("Strictly increasing: [10, 20, 30, 40]",
                new int[]{10, 20, 30, 40}, 30),

            // 7. Strictly decreasing
            new TestCase("Strictly decreasing: [40, 30, 20, 10]",
                new int[]{40, 30, 20, 10}, 30),

            // 8. Alternating peaks & valleys (skipping valleys gives 0 cost)
            new TestCase("Alternating peaks: [10, 50, 10, 50, 10]",
                new int[]{10, 50, 10, 50, 10}, 0),

            // 9. Massive hurdle in the middle
            new TestCase("Massive middle hurdle: [1, 10000, 1]",
                new int[]{1, 10000, 1}, 0),

            // 10. GeeksforGeeks standard test case
            new TestCase("GfG Standard: [10, 20, 30, 10]",
                new int[]{10, 20, 30, 10}, 20),

            // 11. Large array (N = 1000)
            buildLargeArrayTest(1000, "Large Array: 1000 stones alternating 10 and 20")
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            int userRes = frogJumpUser(tc.height);
            int tabRes = frogJumpTabulation(tc.height);
            int memoRes = frogJumpMemo(tc.height);
            int kStepsRes = frogJumpKSteps(tc.height, 2);

            boolean passUser = (userRes == tc.expected);
            boolean passTab = (tabRes == tc.expected);
            boolean passMemo = (memoRes == tc.expected);
            boolean passK = (kStepsRes == tc.expected);
            boolean pass = passUser && passTab && passMemo && passK;

            System.out.printf("Test %2d: %-52s | Expected: %4d%n",
                    (i + 1), tc.description, tc.expected);
            System.out.printf("         User O(1): %4d -> %s | Tabulation: %4d -> %s%n",
                    userRes, passUser ? "[PASS]" : "[FAIL]",
                    tabRes, passTab ? "[PASS]" : "[FAIL]");
            System.out.printf("         Memo:      %4d -> %s | k-Steps(2):  %4d -> %s%n",
                    memoRes, passMemo ? "[PASS]" : "[FAIL]",
                    kStepsRes, passK ? "[PASS]" : "[FAIL]");

            if (pass) {
                passed++;
            } else {
                failed++;
                System.out.println("  >>> FAILED TEST CASE!");
            }
            System.out.println();
        }

        // Run visual trace on the Greedy counterexample
        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (Greedy Trap Counterexample)");
        System.out.println("============================================================================");
        frogJumpWithTrace(new int[]{30, 20, 50, 90});

        System.out.println("\n============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)%n", passed, failed, tests.length);
        System.out.println("============================================================================");

        if (failed > 0) {
            throw new RuntimeException(failed + " tests failed!");
        }
    }

    private static TestCase buildLargeArrayTest(int size, String desc) {
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = (i % 2 == 0) ? 10 : 20;
        }
        // Optimal is to always jump 2 steps (all 10s or all 20s) -> 0 cost!
        int expected = (size % 2 == 1) ? 0 : 10;
        return new TestCase(desc, arr, expected);
    }

    private static class TestCase {
        String description;
        int[] height;
        int expected;

        TestCase(String description, int[] height, int expected) {
            this.description = description;
            this.height = height;
            this.expected = expected;
        }
    }
}
