/**
 * Problem 9: Arranging Coins (LeetCode 441)
 * Pattern: LAST TRUE Boundary Binary Search / Monotonic Sum Function
 *
 * Approaches Implemented:
 * 1. arrangeCoinsBinarySearch : LAST TRUE Binary Search (User's solution, O(log n))
 * 2. arrangeCoinsMath         : Closed-Form Quadratic Formula (O(1) time, O(1) space) -> OPTIMAL
 * 3. arrangeCoinsLinear       : Row-by-Row Simulation (O(sqrt(n)) time)
 */
public class ArrangingCoins {

    /**
     * Approach 1: LAST TRUE Binary Search (User's Solution)
     *
     * Total coins for k complete rows is k * (k + 1) / 2.
     * Find the largest integer k such that k * (k + 1) / 2 <= n.
     * Shape: [T, T, T, ..., T, F, F, F] -> Returns high (LAST TRUE).
     *
     * Time Complexity:  O(log n)
     * Space Complexity: O(1)
     */
    public static int arrangeCoinsBinarySearch(int n) {
        int low = 0;
        int high = n;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (isLevelValid(mid, n)) {
                // mid rows can be completed, search right for a larger valid row count
                low = mid + 1;
            } else {
                // mid rows require too many coins, eliminate mid and everything right
                high = mid - 1;
            }
        }

        // Loop terminates when low > high.
        // high is the largest integer where isLevelValid is true.
        return high;
    }

    /**
     * Predicate: checks if 'level' complete rows require <= n coins.
     * Uses 64-bit long casting to prevent 32-bit integer overflow.
     */
    public static boolean isLevelValid(int level, int n) {
        long sum = (long) level * ((long) level + 1) / 2;
        return sum <= n;
    }

    /**
     * Approach 2: Pure Math Formula (Globally Optimal O(1))
     *
     * Solves k^2 + k - 2n <= 0 directly:
     * k = floor((sqrt(8n + 1) - 1) / 2)
     *
     * Time Complexity:  O(1)
     * Space Complexity: O(1)
     */
    public static int arrangeCoinsMath(int n) {
        // Use 8.0 * n to prevent 32-bit integer overflow when 8 * n exceeds 2^31 - 1
        return (int) ((Math.sqrt(8.0 * n + 1) - 1) / 2);
    }

    /**
     * Approach 3: Linear Simulation (Brute Force)
     *
     * Time Complexity:  O(sqrt(n))
     * Space Complexity: O(1)
     */
    public static int arrangeCoinsLinear(int n) {
        int i = 1;
        while (n >= i) {
            n -= i;
            i++;
        }
        return i - 1;
    }

    /**
     * Default method delegating to Binary Search solution.
     */
    public static int arrangeCoins(int n) {
        return arrangeCoinsBinarySearch(n);
    }

    /**
     * Visual execution trace for Binary Search approach.
     */
    public static int arrangeCoinsWithTrace(int n) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for arrangeCoins(n = " + n + ")");
        System.out.println("Predicate: (k * (k + 1) / 2) <= " + n + " [Find LAST TRUE]");
        System.out.println("--------------------------------------------------");

        int low = 0;
        int high = n;
        int step = 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            long coinsNeeded = (long) mid * ((long) mid + 1) / 2;
            boolean valid = (coinsNeeded <= n);

            System.out.printf("Step %02d: low = %d, high = %d | mid = %d | coinsNeeded = %d%n",
                    step++, low, high, mid, coinsNeeded);

            if (valid) {
                System.out.printf("  -> %d <= %d (VALID) -> search right for larger -> low = %d%n",
                        coinsNeeded, n, mid + 1);
                low = mid + 1;
            } else {
                System.out.printf("  -> %d > %d (TOO MANY) -> eliminate right -> high = %d%n",
                        coinsNeeded, n, mid - 1);
                high = mid - 1;
            }
        }

        System.out.printf("Loop ended (low = %d > high = %d). Result = high = %d complete rows%n",
                low, high, high);
        System.out.println("--------------------------------------------------\n");
        return high;
    }

    /**
     * Test case representation
     */
    static class TestCase {
        String description;
        int n;
        int expected;

        TestCase(String description, int n, int expected) {
            this.description = description;
            this.n = n;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("      PROBLEM 9: ARRANGING COINS (TEST RUN)       ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // Base & Small cases
            new TestCase("Single coin: n = 1", 1, 1),
            new TestCase("Two coins: n = 2 (incomplete 2nd row)", 2, 1),
            new TestCase("Three coins: n = 3 (exact 2 rows)", 3, 2),
            new TestCase("Four coins: n = 4 (incomplete 3rd row)", 4, 2),

            // LeetCode Classic Examples
            new TestCase("LeetCode Example 1: n = 5 (2 rows)", 5, 2),
            new TestCase("Exact 3 rows: n = 6 (1+2+3)", 6, 3),
            new TestCase("LeetCode Example 2: n = 8 (3 rows)", 8, 3),

            // Triangular Numbers (Exact completed rows)
            new TestCase("Triangular number: n = 10 (exact 4 rows)", 10, 4),
            new TestCase("Triangular number: n = 15 (exact 5 rows)", 15, 5),
            new TestCase("Medium number: n = 100", 100, 13),

            // Large inputs & Integer Overflow Tests
            new TestCase("Large input: n = 1804289383", 1804289383, 60070),
            new TestCase("Integer.MAX_VALUE: n = 2147483647 (overflow test)", Integer.MAX_VALUE, 65535)
        };

        int passed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];

            int resBS   = arrangeCoinsBinarySearch(t.n);
            int resMath = arrangeCoinsMath(t.n);

            boolean allMatch = (resBS == t.expected) && (resMath == t.expected);
            if (allMatch) {
                passed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  Input   : n = %d%n", t.n);
            System.out.printf("  Expected: %d | BS = %d | Math O(1) = %d%n", t.expected, resBS, resMath);
            System.out.printf("  Status  : %s%n%n", allMatch ? "[PASS]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed across all approaches!%n", passed, tests.length);
        System.out.println("==================================================\n");

        // Visual step-by-step trace for n = 8 (LeetCode Example 2)
        System.out.println("Visualizing Binary Search trace for n = 8:");
        arrangeCoinsWithTrace(8);
    }
}
