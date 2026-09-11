import java.util.Arrays;

/**
 * ============================================================================
 * Problem 02: Unique Paths (LeetCode 62 - Medium)
 * Pattern 02: 2D Grid Dynamic Programming / Combinatorial Path Counting
 * ============================================================================
 *
 * Problem Statement:
 * There is a robot on an m x n grid. The robot is initially located at the
 * top-left corner (i.e., grid[0][0]). The robot tries to move to the
 * bottom-right corner (i.e., grid[m - 1][n - 1]). The robot can only move
 * either DOWN or RIGHT at any point in time.
 *
 * Given the two integers m and n, return the number of possible unique paths
 * that the robot can take to reach the bottom-right corner.
 *
 * Constraints:
 * 1 <= m, n <= 100
 * The answer is guaranteed to be <= 2 * 10^9.
 *
 * Implementations included:
 * 1. uniquePathsUserSpaceOptimized: User's Sol 4 - 1D rolling array O(m * n) Time, O(n) Space
 * 2. uniquePathsCombinatorics: Mathematical O(min(m, n)) Time, O(1) Space via Binomial Coefficient
 * 3. uniquePathsTwoRows: Canonical 2-row rolling array O(m * n) Time, O(n) Space
 * 4. uniquePathsTabulation: User's Sol 3 - Bottom-Up Tabulation O(m * n) Time, O(m * n) Space
 * 5. uniquePathsMemoization: User's Sol 2 - Top-Down Memoization O(m * n) Time, O(m * n) Space
 * 6. uniquePathsRecursion: User's Sol 1 - Pure Recursion (tested on small grids m + n <= 16)
 * 7. uniquePathsWithTrace: Step-by-step visual ASCII grid showing path accumulation
 * ============================================================================
 */
public class UniquePaths {

    // -------------------------------------------------------------------------
    // Approach 1: User's Sol 4 - Single 1D Rolling Array (O(m * n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    // dp[j] before update = top cell value dp[i - 1][j].
    // dp[j - 1] after update = left cell value dp[i][j - 1].
    // Transition: dp[j] = dp[j] + dp[j - 1].
    public static int uniquePathsUserSpaceOptimized(int m, int n) {
        if (m <= 0 || n <= 0) return 0;

        int[] dp = new int[n];
        Arrays.fill(dp, 1);

        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                dp[j] = dp[j] + dp[j - 1];
            }
        }

        return dp[n - 1];
    }

    // -------------------------------------------------------------------------
    // Approach 2: Mathematical Combinatorics (O(min(m, n)) Time, O(1) Space)
    // -------------------------------------------------------------------------
    // Total steps needed: (m - 1) Down + (n - 1) Right = (m + n - 2) steps.
    // Total unique paths = C(m + n - 2, m - 1) = C(m + n - 2, n - 1).
    // Computed iteratively with 64-bit long multiplication to prevent overflow.
    public static int uniquePathsCombinatorics(int m, int n) {
        if (m <= 0 || n <= 0) return 0;
        int totalSteps = m + n - 2;
        int k = Math.min(m - 1, n - 1);

        long result = 1;
        for (int i = 1; i <= k; i++) {
            result = result * (totalSteps - i + 1) / i;
        }

        return (int) result;
    }

    // -------------------------------------------------------------------------
    // Approach 3: Canonical Two-Row Space-Optimized (O(m * n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    // Makes the row-to-row transition explicitly clear: curr[j] = prev[j] + curr[j - 1].
    public static int uniquePathsTwoRows(int m, int n) {
        if (m <= 0 || n <= 0) return 0;

        int[] prev = new int[n];
        Arrays.fill(prev, 1);

        for (int i = 1; i < m; i++) {
            int[] curr = new int[n];
            curr[0] = 1; // Leftmost column always has 1 path
            for (int j = 1; j < n; j++) {
                curr[j] = prev[j] + curr[j - 1];
            }
            prev = curr;
        }

        return prev[n - 1];
    }

    // -------------------------------------------------------------------------
    // Approach 4: User's Sol 3 - Bottom-Up Tabulation (O(m * n) Time, O(m * n) Space)
    // -------------------------------------------------------------------------
    // dp[i][j] = number of unique paths to reach cell (i, j) from (0, 0).
    public static int uniquePathsTabulation(int m, int n) {
        if (m <= 0 || n <= 0) return 0;

        int[][] dp = new int[m][n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 || j == 0) {
                    dp[i][j] = 1;
                } else {
                    dp[i][j] = dp[i - 1][j] + dp[i][j - 1];
                }
            }
        }

        return dp[m - 1][n - 1];
    }

    // -------------------------------------------------------------------------
    // Approach 5: User's Sol 2 - Top-Down Memoization (O(m * n) Time, O(m * n) Space)
    // -------------------------------------------------------------------------
    public static int uniquePathsMemoization(int m, int n) {
        if (m <= 0 || n <= 0) return 0;

        int[][] dp = new int[m][n];
        for (int[] arr : dp) {
            Arrays.fill(arr, -1);
        }

        return findUniquePaths(m, n, dp);
    }

    private static int findUniquePaths(int m, int n, int[][] dp) {
        if (m == 1 && n == 1) return 1;
        if ((m == 2 && n == 1) || (m == 1 && n == 2)) return 1;
        if (dp[m - 1][n - 1] != -1) return dp[m - 1][n - 1];

        int top = 0;
        int left = 0;

        if (m - 1 != 0) top = findUniquePaths(m - 1, n, dp);
        if (n - 1 != 0) left = findUniquePaths(m, n - 1, dp);

        return dp[m - 1][n - 1] = top + left;
    }

    // -------------------------------------------------------------------------
    // Approach 6: User's Sol 1 - Pure Recursion (O(2^(m+n)) Time, O(m+n) Stack)
    // -------------------------------------------------------------------------
    public static int uniquePathsRecursion(int m, int n) {
        if (m == 1 && n == 1) return 1;
        if ((m == 2 && n == 1) || (m == 1 && n == 2)) return 1;

        int top = 0;
        int left = 0;

        if (m - 1 != 0) top = uniquePathsRecursion(m - 1, n);
        if (n - 1 != 0) left = uniquePathsRecursion(m, n - 1);

        return top + left;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper for Interview Demonstrations
    // -------------------------------------------------------------------------
    public static void uniquePathsWithTrace(int m, int n) {
        System.out.println("============================================================================");
        System.out.printf("VISUAL GRID DP TRACE: %d x %d Grid%n", m, n);
        System.out.println("============================================================================");

        int[][] dp = new int[m][n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 || j == 0) {
                    dp[i][j] = 1;
                } else {
                    dp[i][j] = dp[i - 1][j] + dp[i][j - 1];
                }
            }
        }

        System.out.println("Grid Path Accumulation (Pascal's Grid):");
        for (int i = 0; i < m; i++) {
            System.out.printf("Row %2d:  ", i);
            for (int j = 0; j < n; j++) {
                System.out.printf("%6d ", dp[i][j]);
            }
            System.out.println();
        }

        int totalSteps = m + n - 2;
        int downSteps = m - 1;
        int rightSteps = n - 1;
        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("Total Path Moves: %d steps (%d Down, %d Right)%n", totalSteps, downSteps, rightSteps);
        System.out.printf("Combinatorial Formulation: C(%d, %d) = %d%n", totalSteps, Math.min(downSteps, rightSteps), dp[m - 1][n - 1]);
        System.out.printf("Final Unique Paths to Destination (%d, %d): %d%n", m - 1, n - 1, dp[m - 1][n - 1]);
        System.out.println("============================================================================\n");
    }

    // -------------------------------------------------------------------------
    // Test Harness & Verification Suite
    // -------------------------------------------------------------------------
    static class TestCase {
        String name;
        int m;
        int n;
        int expected;

        TestCase(String name, int m, int n, int expected) {
            this.name = name;
            this.m = m;
            this.n = n;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 02: Unique Paths (LeetCode 62 - Medium)");
        System.out.println(" Verification Test Suite Across All Paradigms");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. LeetCode Example 1: 3 x 7 grid -> 28
            new TestCase("LC Ex 1: 3 x 7 grid", 3, 7, 28),

            // 2. LeetCode Example 2: 3 x 2 grid -> 3
            new TestCase("LC Ex 2: 3 x 2 grid", 3, 2, 3),

            // 3. Single cell: 1 x 1 grid -> 1
            new TestCase("Single Cell (1 x 1)", 1, 1, 1),

            // 4. Single row: 1 x 10 grid -> 1 (only right moves possible)
            new TestCase("Single Row (1 x 10)", 1, 10, 1),

            // 5. Single column: 10 x 1 grid -> 1 (only down moves possible)
            new TestCase("Single Column (10 x 1)", 10, 1, 1),

            // 6. 2 x 2 small square -> 2
            new TestCase("Small Square (2 x 2)", 2, 2, 2),

            // 7. 3 x 3 square -> 6
            new TestCase("Square (3 x 3)", 3, 3, 6),

            // 8. 4 x 4 square -> 20
            new TestCase("Square (4 x 4)", 4, 4, 20),

            // 9. Symmetric inversion: 7 x 3 grid -> 28 (identical to 3 x 7)
            new TestCase("Symmetric Inversion (7 x 3)", 7, 3, 28),

            // 10. Non-square: 3 x 4 grid -> 10
            new TestCase("Non-Square (3 x 4)", 3, 4, 10),

            // 11. 5 x 5 square grid -> 70
            new TestCase("Square (5 x 5)", 5, 5, 70),

            // 12. Larger grid: 10 x 10 grid -> C(18, 9) = 48620
            new TestCase("Large Square (10 x 10)", 10, 10, 48620),

            // 13. LeetCode Max Constraint Scale: 23 x 12 grid -> C(33, 11) = 193536720
            new TestCase("Scale Test (23 x 12)", 23, 12, 193536720)
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];

            int userOptRes = uniquePathsUserSpaceOptimized(tc.m, tc.n);
            int combRes = uniquePathsCombinatorics(tc.m, tc.n);
            int twoRowsRes = uniquePathsTwoRows(tc.m, tc.n);
            int tabRes = uniquePathsTabulation(tc.m, tc.n);
            int memoRes = uniquePathsMemoization(tc.m, tc.n);

            boolean passUserOpt = (userOptRes == tc.expected);
            boolean passComb = (combRes == tc.expected);
            boolean passTwoRows = (twoRowsRes == tc.expected);
            boolean passTab = (tabRes == tc.expected);
            boolean passMemo = (memoRes == tc.expected);

            boolean passRecurse = true;
            if (tc.m + tc.n <= 14) {
                int recurseRes = uniquePathsRecursion(tc.m, tc.n);
                passRecurse = (recurseRes == tc.expected);
            }

            boolean allPass = passUserOpt && passComb && passTwoRows && passTab && passMemo && passRecurse;

            if (allPass) {
                passed++;
                System.out.printf("Test %2d: [PASS] %-35s => Result: %d%n", (i + 1), tc.name, userOptRes);
            } else {
                failed++;
                System.out.printf("Test %2d: [FAIL] %-35s => Expected: %d, Got: UserOpt=%d, Comb=%d, TwoRows=%d, Tab=%d, Memo=%d%n",
                        (i + 1), tc.name, tc.expected, userOptRes, combRes, twoRowsRes, tabRes, memoRes);
            }
        }

        System.out.println("----------------------------------------------------------------------------");
        System.out.printf("SUMMARY: %d / %d Tests Passed (%s)%n", passed, tests.length,
                failed == 0 ? "100% PASS - ALL IMPLEMENTATIONS VERIFIED" : "FAILURES DETECTED");
        System.out.println("============================================================================");

        // Visual traces for demonstration
        uniquePathsWithTrace(3, 7);
        uniquePathsWithTrace(3, 3);
    }
}
