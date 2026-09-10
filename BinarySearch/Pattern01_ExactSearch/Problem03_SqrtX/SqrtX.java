/**
 * Problem 2: Sqrt(x) (LeetCode 69)
 * Pattern: Last True / Largest Valid Boundary Binary Search
 *
 * Core Concept:
 * Find the largest integer i such that i * i <= x.
 * Predicate: isValid(i) = (long) i * i <= x
 * Monotonic Shape: [T, T, T, ..., T, F, F, F] -> Find LAST TRUE.
 */
public class SqrtX {

    /**
     * Canonical LAST TRUE Binary Search for Integer Square Root.
     *
     * Time Complexity:  O(log x)
     * Space Complexity: O(1)
     *
     * @param x Non-negative integer
     * @return The square root of x rounded down to the nearest integer
     */
    public static int mySqrt(int x) {
        int low = 0;
        int high = x;

        while (low <= high) {
            int mid = low + (high - low) / 2; // Prevents midpoint overflow

            // CRITICAL: Cast mid to long BEFORE multiplication to prevent 32-bit integer overflow
            if ((long) mid * mid <= x) {
                // mid is valid, but a larger valid value might exist to the right
                low = mid + 1;
            } else {
                // mid is invalid (too large), eliminate mid and everything to its right
                high = mid - 1;
            }
        }

        // Loop terminates when low > high.
        // high is the largest integer whose square <= x (the LAST TRUE position).
        return high;
    }

    /**
     * Helper version with step-by-step trace for learning/visualization.
     */
    public static int mySqrtWithTrace(int x) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for mySqrt(x = " + x + ")");
        System.out.println("Predicate: (long) mid * mid <= " + x + " [Find LAST TRUE]");
        System.out.println("--------------------------------------------------");

        int low = 0;
        int high = x;
        int step = 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            long square = (long) mid * mid;
            boolean isValid = (square <= x);

            System.out.printf("Step %d: low = %d, high = %d | mid = %d (mid^2 = %d)%n",
                    step++, low, high, mid, square);

            if (isValid) {
                System.out.printf("        %d <= %d (TRUE)  -> search right for better -> low = %d%n",
                        square, x, mid + 1);
                low = mid + 1;
            } else {
                System.out.printf("        %d > %d (FALSE) -> eliminate right -> high = %d%n",
                        square, x, mid - 1);
                high = mid - 1;
            }
        }

        System.out.printf("Loop ended (low = %d > high = %d). Result = high = %d%n", low, high, high);
        System.out.println("--------------------------------------------------\n");
        return high;
    }

    /**
     * Test case representation
     */
    static class TestCase {
        String description;
        int x;
        int expected;

        TestCase(String description, int x, int expected) {
            this.description = description;
            this.x = x;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("         PROBLEM 2: SQRT(X) (TEST RUN)            ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // Boundary cases (0 and 1)
            new TestCase("Zero (minimum non-negative input)", 0, 0),
            new TestCase("One (smallest non-zero perfect square)", 1, 1),

            // Small inputs (between perfect squares)
            new TestCase("Two (smallest non-square, sqrt(2) ≈ 1.414)", 2, 1),
            new TestCase("Three (sqrt(3) ≈ 1.732)", 3, 1),
            new TestCase("Four (exact square: 2^2 = 4)", 4, 2),

            // Classic examples from explanation
            new TestCase("Eight (floor of sqrt(8) = 2)", 8, 2),
            new TestCase("Nine (exact square: 3^2 = 9)", 9, 3),
            new TestCase("Ten (trace example: floor of sqrt(10) = 3)", 10, 3),
            new TestCase("Fifteen (one below 16)", 15, 3),
            new TestCase("Sixteen (exact square: 4^2 = 16)", 16, 4),

            // Medium numbers
            new TestCase("Twenty-five (exact square: 5^2 = 25)", 25, 5),
            new TestCase("Twenty-six (one above 25)", 26, 5),
            new TestCase("Ninety-nine (one below 100)", 99, 9),
            new TestCase("One hundred (exact square: 10^2 = 100)", 100, 10),
            new TestCase("One thousand (floor of sqrt(1000) = 31)", 1000, 31),

            // Large inputs & Integer Overflow tests
            new TestCase("Large number just below 46340^2", 2147395599, 46339),
            new TestCase("Integer.MAX_VALUE (2147483647) - checks 64-bit cast", Integer.MAX_VALUE, 46340)
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];
            int actual = mySqrt(t.x);
            boolean isPass = (actual == t.expected);

            if (isPass) {
                passed++;
            } else {
                failed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  Input   : x = %d%n", t.x);
            System.out.printf("  Expected: %d | Actual: %d | Status: %s%n%n",
                    t.expected, actual, isPass ? "[PASS]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d Passed, %d Failed (Total: %d)%n", passed, failed, tests.length);
        System.out.println("==================================================\n");

        // Step-by-step visual trace for x = 10 as explained in the guide
        System.out.println("Visualizing binary search steps for x = 10:");
        mySqrtWithTrace(10);
    }
}
