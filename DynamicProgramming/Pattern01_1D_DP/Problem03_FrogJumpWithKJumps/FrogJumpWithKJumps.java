import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * Problem 03: Frog Jump with K Jumps (GeeksforGeeks / AtCoder Frog 2)
 * Pattern 01: 1D Dynamic Programming / Linear Recurrence with Multi-Way Branching
 * ============================================================================
 *
 * A frog is on stone 0 and wants to reach stone n - 1.
 * From stone i, it can jump to stone i + j for any 1 <= j <= k (provided i + j < n).
 * The cost of jumping from i to i + j is |height[i] - height[i + j]|.
 * Return the minimum total energy cost to reach stone n - 1.
 *
 * Implementations included:
 * 1. frogJumpUser: User's Tabulation Solution with List<Integer>
 * 2. frogJumpTabulation: Canonical Bottom-Up DP O(n * k) Time, O(n) Space
 * 3. frogJumpMemo: Top-Down Memoization O(n * k) Time, O(n) Space
 * 4. frogJumpSpaceOptimized: Circular Buffer O(n * k) Time, O(k) Space
 * 5. frogJumpWithTrace: Step-by-step visual trace showing multi-branch comparisons
 * ============================================================================
 */
public class FrogJumpWithKJumps {

    // -------------------------------------------------------------------------
    // Approach 1: User's Tabulation Solution
    // -------------------------------------------------------------------------
    public static int frogJumpUser(int n, List<Integer> height, int k) {
        if (height == null || n <= 1) return 0;
        int[] dp = new int[n];
        Arrays.fill(dp, -1);
        dp[0] = 0;

        for (int i = 1; i < n; i++) {
            int mmSteps = Integer.MAX_VALUE;

            for (int j = 1; j <= k; j++) {
                if (i - j >= 0) {
                    int jump = dp[i - j] + Math.abs(height.get(i) - height.get(i - j));
                    mmSteps = Math.min(mmSteps, jump);
                }
            }
            dp[i] = mmSteps;
        }

        return dp[n - 1];
    }

    // Overload for primitive int[]
    public static int frogJumpUser(int[] height, int k) {
        if (height == null || height.length <= 1) return 0;
        List<Integer> list = new ArrayList<>();
        for (int h : height) list.add(h);
        return frogJumpUser(height.length, list, k);
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical Bottom-Up Tabulation with Early Loop Exit
    // -------------------------------------------------------------------------
    public static int frogJumpTabulation(int[] height, int k) {
        if (height == null || height.length <= 1) return 0;
        int n = height.length;
        int[] dp = new int[n];
        dp[0] = 0;

        for (int i = 1; i < n; i++) {
            int minCost = Integer.MAX_VALUE;
            // Early loop bound: terminate as soon as j > i
            for (int j = 1; j <= k && i - j >= 0; j++) {
                int jumpCost = dp[i - j] + Math.abs(height[i] - height[i - j]);
                minCost = Math.min(minCost, jumpCost);
            }
            dp[i] = minCost;
        }

        return dp[n - 1];
    }

    // -------------------------------------------------------------------------
    // Approach 3: Top-Down DP with Memoization
    // -------------------------------------------------------------------------
    public static int frogJumpMemo(int[] height, int k) {
        if (height == null || height.length <= 1) return 0;
        int n = height.length;
        int[] memo = new int[n];
        Arrays.fill(memo, -1);
        return solveMemo(n - 1, height, k, memo);
    }

    private static int solveMemo(int i, int[] height, int k, int[] memo) {
        if (i == 0) return 0;
        if (memo[i] != -1) return memo[i];

        int minCost = Integer.MAX_VALUE;
        for (int j = 1; j <= k && i - j >= 0; j++) {
            int jump = solveMemo(i - j, height, k, memo) + Math.abs(height[i] - height[i - j]);
            minCost = Math.min(minCost, jump);
        }

        return memo[i] = minCost;
    }

    // -------------------------------------------------------------------------
    // Approach 4: Space-Optimized O(k) Circular Buffer
    // -------------------------------------------------------------------------
    public static int frogJumpSpaceOptimized(int[] height, int k) {
        if (height == null || height.length <= 1) return 0;
        int n = height.length;

        // Circular buffer storing only the previous k states
        int[] dp = new int[k];
        dp[0] = 0;

        for (int i = 1; i < n; i++) {
            int minCost = Integer.MAX_VALUE;
            for (int j = 1; j <= k && i - j >= 0; j++) {
                int jump = dp[(i - j) % k] + Math.abs(height[i] - height[i - j]);
                minCost = Math.min(minCost, jump);
            }
            dp[i % k] = minCost;
        }

        return dp[(n - 1) % k];
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static int frogJumpWithTrace(int[] height, int k) {
        System.out.printf("%n  === TRACE: Frog Jump with k = %d on Heights %s ===%n", k, Arrays.toString(height));
        if (height == null || height.length <= 1) {
            System.out.println("  Base case: 0 energy.");
            return 0;
        }

        int n = height.length;
        int[] dp = new int[n];
        dp[0] = 0;

        for (int i = 1; i < n; i++) {
            System.out.printf("  Stone %d (Height %3d):%n", i, height[i]);
            int minCost = Integer.MAX_VALUE;
            for (int j = 1; j <= k && i - j >= 0; j++) {
                int jump = dp[i - j] + Math.abs(height[i] - height[i - j]);
                System.out.printf("    <- Jump %d steps from Stone %d: cost %2d + |%d - %d| = %3d%n",
                        j, i - j, dp[i - j], height[i], height[i - j], jump);
                minCost = Math.min(minCost, jump);
            }
            dp[i] = minCost;
            System.out.printf("    => Optimal dp[%d] = %d%n%n", i, dp[i]);
        }

        System.out.printf("  --> Minimum Total Energy to reach Stone %d: %d%n", n - 1, dp[n - 1]);
        return dp[n - 1];
    }

    // -------------------------------------------------------------------------
    // Test Harness & Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 03: Frog Jump with K Jumps (GeeksforGeeks / AtCoder Frog 2)");
        System.out.println(" Multi-Implementation Verification & Complexity Audit");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. User's Main Example with k = 2
            new TestCase("User's Example: [30, 10, 60, 10, 60, 50], k=2",
                new int[]{30, 10, 60, 10, 60, 50}, 2, 40),

            // 2. User's Example with k = 3 (0 -> 2 cost 30, 2 -> 5 cost 10 -> 40)
            new TestCase("User's Example with k=3",
                new int[]{30, 10, 60, 10, 60, 50}, 3, 40),

            // 3. Single stone
            new TestCase("Single stone (n = 1)",
                new int[]{10}, 3, 0),

            // 4. k = 1 (strictly adjacent steps)
            new TestCase("k = 1 strictly adjacent: [10, 20, 30, 40]",
                new int[]{10, 20, 30, 40}, 1, 30),

            // 5. k >= n (Direct single leap from 0 to n - 1)
            new TestCase("Super-Frog k >= n: direct jump [10, 500, 1000, 15]",
                new int[]{10, 500, 1000, 15}, 4, 5),

            // 6. Flat heights (0 cost)
            new TestCase("Flat heights: [10, 10, 10, 10], k=2",
                new int[]{10, 10, 10, 10}, 2, 0),

            // 7. Alternating hurdles with k = 2 (leap over hurdles)
            new TestCase("Alternating hurdles: [10, 100, 10, 100, 10], k=2",
                new int[]{10, 100, 10, 100, 10}, 2, 0),

            // 8. Wide hurdles with k = 4 (leap over 3 hurdles)
            new TestCase("Wide hurdles: [10, 100, 200, 300, 10], k=4",
                new int[]{10, 100, 200, 300, 10}, 4, 0),

            // 9. AtCoder Frog 2 sample: [40, 10, 20, 70, 80, 10, 20], k=4
            // Optimal path: 0 -> 2 (cost |40 - 20| = 20), 2 -> 6 (4-step jump, cost |20 - 20| = 0) => Total = 20
            new TestCase("AtCoder Sample: [40, 10, 20, 70, 80, 10, 20], k=4",
                new int[]{40, 10, 20, 70, 80, 10, 20}, 4, 20),

            // 10. Strictly increasing: [10, 30, 40, 50, 20], k=3
            new TestCase("General test: [10, 30, 40, 50, 20], k=3",
                new int[]{10, 30, 40, 50, 20}, 3, 30),

            // 11. Large array: 1000 stones with k = 5
            buildLargeArrayTest(1000, 5, "Large array: 1000 stones, k=5")
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            int userRes = frogJumpUser(tc.height, tc.k);
            int tabRes = frogJumpTabulation(tc.height, tc.k);
            int memoRes = frogJumpMemo(tc.height, tc.k);
            int optRes = frogJumpSpaceOptimized(tc.height, tc.k);

            boolean passUser = (userRes == tc.expected);
            boolean passTab = (tabRes == tc.expected);
            boolean passMemo = (memoRes == tc.expected);
            boolean passOpt = (optRes == tc.expected);
            boolean pass = passUser && passTab && passMemo && passOpt;

            System.out.printf("Test %2d: %-52s | Expected: %4d%n",
                    (i + 1), tc.description, tc.expected);
            System.out.printf("         User:       %4d -> %s | Tabulation: %4d -> %s%n",
                    userRes, passUser ? "[PASS]" : "[FAIL]",
                    tabRes, passTab ? "[PASS]" : "[FAIL]");
            System.out.printf("         Memo:       %4d -> %s | CircularO(k):%4d -> %s%n",
                    memoRes, passMemo ? "[PASS]" : "[FAIL]",
                    optRes, passOpt ? "[PASS]" : "[FAIL]");

            if (pass) {
                passed++;
            } else {
                failed++;
                System.out.println("  >>> FAILED TEST CASE!");
            }
            System.out.println();
        }

        // Run visual trace on Test Case 1
        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (User Example with k = 2)");
        System.out.println("============================================================================");
        frogJumpWithTrace(new int[]{30, 10, 60, 10, 60, 50}, 2);

        System.out.println("\n============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)%n", passed, failed, tests.length);
        System.out.println("============================================================================");

        if (failed > 0) {
            throw new RuntimeException(failed + " tests failed!");
        }
    }

    private static TestCase buildLargeArrayTest(int size, int k, String desc) {
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = (i % k == 0) ? 10 : 100;
        }
        // Jumping k steps hits only the 10s -> cost 0
        int expected = (size % k == 1) ? 0 : 90;
        return new TestCase(desc, arr, k, expected);
    }

    private static class TestCase {
        String description;
        int[] height;
        int k;
        int expected;

        TestCase(String description, int[] height, int k, int expected) {
            this.description = description;
            this.height = height;
            this.k = k;
            this.expected = expected;
        }
    }
}
