import java.util.Arrays;

/**
 * ============================================================================
 * Problem 01: Climbing Stairs (LeetCode 70 - Easy)
 * Pattern 01: 1D Dynamic Programming / Linear Recurrence
 * ============================================================================
 *
 * You are climbing a staircase. It takes n steps to reach the top.
 * Each time you can either climb 1 or 2 steps.
 * In how many distinct ways can you climb to the top?
 *
 * Constraints:
 * - 1 <= n <= 45
 *
 * Implementations included:
 * 1. climbStairsUser: Space-Optimized O(n) Time, O(1) Space
 * 2. climbStairsTabulation: Bottom-Up DP O(n) Time, O(n) Space
 * 3. climbStairsMemo: Top-Down DP with Memoization O(n) Time, O(n) Space
 * 4. climbStairsMatrix: Matrix Exponentiation O(log n) Time, O(1) Space
 * 5. climbStairsWithTrace: Visual step-by-step state transition tracer
 * ============================================================================
 */
public class ClimbingStairs {

    // -------------------------------------------------------------------------
    // Approach 1: User's Space-Optimized Solution (O(n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    public static int climbStairsUser(int n) {
        if (n <= 1) return 1;
        int prev1 = 1;
        int prev2 = 1;
        int curr = 0;

        for (int i = 2; i <= n; i++) {
            curr = prev1 + prev2;
            prev2 = prev1;
            prev1 = curr;
        }

        return prev1;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Bottom-Up Tabulation (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    public static int climbStairsTabulation(int n) {
        if (n <= 1) return 1;
        int[] dp = new int[n + 1];
        dp[0] = 1;
        dp[1] = 1;

        for (int i = 2; i <= n; i++) {
            dp[i] = dp[i - 1] + dp[i - 2];
        }

        return dp[n];
    }

    // -------------------------------------------------------------------------
    // Approach 3: Top-Down Memoization (O(n) Time, O(n) Space)
    // -------------------------------------------------------------------------
    public static int climbStairsMemo(int n) {
        int[] memo = new int[n + 1];
        return memoHelper(n, memo);
    }

    private static int memoHelper(int n, int[] memo) {
        if (n <= 1) return 1;
        if (memo[n] != 0) return memo[n];
        return memo[n] = memoHelper(n - 1, memo) + memoHelper(n - 2, memo);
    }

    // -------------------------------------------------------------------------
    // Approach 4: Matrix Exponentiation (O(log n) Time, O(1) Space)
    // -------------------------------------------------------------------------
    public static int climbStairsMatrix(int n) {
        if (n <= 1) return 1;
        int[][] T = {{1, 1}, {1, 0}};
        power(T, n);
        return T[0][0]; // Equivalent to F(n+1)
    }

    private static void power(int[][] M, int p) {
        int[][] res = {{1, 0}, {0, 1}}; // Identity matrix
        while (p > 0) {
            if ((p & 1) == 1) {
                multiply(res, M);
            }
            multiply(M, M);
            p >>= 1;
        }
        M[0][0] = res[0][0];
        M[0][1] = res[0][1];
        M[1][0] = res[1][0];
        M[1][1] = res[1][1];
    }

    private static void multiply(int[][] A, int[][] B) {
        int x = A[0][0] * B[0][0] + A[0][1] * B[1][0];
        int y = A[0][0] * B[0][1] + A[0][1] * B[1][1];
        int z = A[1][0] * B[0][0] + A[1][1] * B[1][0];
        int w = A[1][0] * B[0][1] + A[1][1] * B[1][1];
        A[0][0] = x;
        A[0][1] = y;
        A[1][0] = z;
        A[1][1] = w;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static int climbStairsWithTrace(int n) {
        System.out.printf("%n  === TRACE: Climbing Stairs for n = %d ===%n", n);
        if (n <= 1) {
            System.out.printf("  Base case n=%d -> 1 way%n", n);
            return 1;
        }

        int prev2 = 1; // ways(0)
        int prev1 = 1; // ways(1)
        System.out.println("  Base cases: ways(0) = 1, ways(1) = 1");

        for (int i = 2; i <= n; i++) {
            int curr = prev1 + prev2;
            System.out.printf("  Step %2d: ways(%d) = ways(%d) + ways(%d) = %d + %d = %d%n",
                    i, i, i - 1, i - 2, prev1, prev2, curr);
            prev2 = prev1;
            prev1 = curr;
        }

        System.out.printf("  --> Total distinct ways to climb %d stairs: %d%n", n, prev1);
        return prev1;
    }

    // -------------------------------------------------------------------------
    // Test Harness & Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 01: Climbing Stairs (LeetCode 70)");
        System.out.println(" Pattern 01: 1D Dynamic Programming - Multi-Implementation Test Suite");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            new TestCase("Base Case: n = 1", 1, 1),
            new TestCase("Base Case: n = 2", 2, 2),
            new TestCase("Base Case: n = 3", 3, 3),
            new TestCase("Small step: n = 4", 4, 5),
            new TestCase("Small step: n = 5", 5, 8),
            new TestCase("Small step: n = 6", 6, 13),
            new TestCase("Small step: n = 7", 7, 21),
            new TestCase("Medium step: n = 10", 10, 89),
            new TestCase("Medium step: n = 15", 15, 987),
            new TestCase("Medium step: n = 20", 20, 10946),
            new TestCase("Upper range: n = 30", 30, 1346269),
            new TestCase("Upper range: n = 35", 35, 14930352),
            new TestCase("Max constraint: n = 45", 45, 1836311903)
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            int userRes = climbStairsUser(tc.n);
            int tabRes = climbStairsTabulation(tc.n);
            int memoRes = climbStairsMemo(tc.n);
            int matrixRes = climbStairsMatrix(tc.n);

            boolean passUser = (userRes == tc.expected);
            boolean passTab = (tabRes == tc.expected);
            boolean passMemo = (memoRes == tc.expected);
            boolean passMatrix = (matrixRes == tc.expected);
            boolean pass = passUser && passTab && passMemo && passMatrix;

            System.out.printf("Test %2d: %-30s | n: %2d | Expected: %10d%n",
                    (i + 1), tc.description, tc.n, tc.expected);
            System.out.printf("         User O(1): %10d -> %s | Tabulation: %10d -> %s%n",
                    userRes, passUser ? "[PASS]" : "[FAIL]",
                    tabRes, passTab ? "[PASS]" : "[FAIL]");
            System.out.printf("         Memo:      %10d -> %s | Matrix:     %10d -> %s%n",
                    memoRes, passMemo ? "[PASS]" : "[FAIL]",
                    matrixRes, passMatrix ? "[PASS]" : "[FAIL]");

            if (pass) {
                passed++;
            } else {
                failed++;
                System.out.println("  >>> FAILED TEST CASE!");
            }
            System.out.println();
        }

        // Run visual trace on n = 5
        System.out.println("============================================================================");
        System.out.println(" Visual Trace Demonstration (n = 5)");
        System.out.println("============================================================================");
        climbStairsWithTrace(5);

        System.out.println("\n============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)%n", passed, failed, tests.length);
        System.out.println("============================================================================");

        if (failed > 0) {
            throw new RuntimeException(failed + " tests failed!");
        }
    }

    private static class TestCase {
        String description;
        int n;
        int expected;

        TestCase(String description, int n, int expected) {
            this.description = description;
            this.n = n;
            this.expected = expected;
        }
    }
}
