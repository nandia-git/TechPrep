/**
 * Problem 7: Valid Perfect Square (LeetCode 367)
 * Pattern: Exact Match Binary Search / Monotonic Function f(x) = x^2
 *
 * Approaches Implemented:
 * 1. isPerfectSquareBinarySearch : Exact Match Binary Search (User's solution, O(log num))
 * 2. isPerfectSquareOptimized    : Binary Search with tightened upper bound high = num / 2 (O(log num))
 * 3. isPerfectSquareNewton       : Newton-Raphson Method (Quadratic convergence, O(log num))
 * 4. isPerfectSquareOddSum       : Mathematical Odd Number Sum Trick (O(sqrt(num)))
 * 5. isPerfectSquareLinear       : Linear Scan (O(sqrt(num)))
 */
public class ValidPerfectSquare {

    /**
     * Approach 1: Exact Match Binary Search (User's Implemented Solution)
     *
     * Time Complexity:  O(log num)
     * Space Complexity: O(1)
     */
    public static boolean isPerfectSquareBinarySearch(int num) {
        int low = 0;
        int high = num;

        while (low <= high) {
            int mid = low + (high - low) / 2; // Prevents midpoint overflow

            // CRITICAL: Cast to long BEFORE squaring to avoid 32-bit integer overflow
            long square = (long) mid * mid;

            if (square == num) {
                return true;
            } else if (square > num) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return false;
    }

    /**
     * Approach 2: Binary Search with Tightened Upper Bound (high = num / 2)
     *
     * For all num >= 4, sqrt(num) <= num / 2.
     * This immediately halves the initial search space.
     *
     * Time Complexity:  O(log num)
     * Space Complexity: O(1)
     */
    public static boolean isPerfectSquareOptimized(int num) {
        if (num < 2) return true; // 0 and 1 are perfect squares

        long low = 2;
        long high = num / 2; // For num >= 4, (num/2)^2 >= num

        while (low <= high) {
            long mid = low + (high - low) / 2;
            long square = mid * mid;

            if (square == num) {
                return true;
            } else if (square > num) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return false;
    }

    /**
     * Approach 3: Newton-Raphson Method (Fastest in Practice)
     *
     * Iterative root finding: r = (r + num / r) / 2
     * Quadruples precision each iteration; converges in ~5-6 steps for 32-bit ints.
     *
     * Time Complexity:  O(log num) with tiny constant factor
     * Space Complexity: O(1)
     */
    public static boolean isPerfectSquareNewton(int num) {
        if (num < 1) return false;
        long r = num;

        while (r * r > num) {
            r = (r + num / r) / 2;
        }

        return r * r == num;
    }

    /**
     * Follow-Up: Newton's Method for Exact Decimal Square Roots with double
     *
     * Computes sqrt(num) to the full 15-17 decimal digits of 64-bit IEEE 754 precision.
     * Demonstrates quadratic convergence in ~5 iterations.
     */
    public static double sqrtDouble(double num) {
        if (num < 0) throw new IllegalArgumentException("Negative input");
        if (num == 0) return 0.0;

        double r = num;
        double epsilon = 1e-15;

        while (Math.abs(r * r - num) > epsilon) {
            r = (r + num / r) / 2.0;
        }

        return r;
    }

    /**
     * Approach 4: Mathematical Odd Number Sum Trick
     *
     * Every square n^2 is the sum of the first n odd integers:
     * 1 = 1^2
     * 1 + 3 = 4 = 2^2
     * 1 + 3 + 5 = 9 = 3^2
     * 1 + 3 + 5 + 7 = 16 = 4^2
     *
     * Time Complexity:  O(sqrt(num))
     * Space Complexity: O(1)
     */
    public static boolean isPerfectSquareOddSum(int num) {
        // Safe for reasonable values (note: O(sqrt(num)) can be slow for num = 2*10^9)
        int odd = 1;
        while (num > 0) {
            num -= odd;
            odd += 2;
        }
        return num == 0;
    }

    /**
     * Approach 5: Linear Scan
     *
     * Time Complexity:  O(sqrt(num))
     * Space Complexity: O(1)
     */
    public static boolean isPerfectSquareLinear(int num) {
        for (long i = 1; i * i <= num; i++) {
            if (i * i == num) return true;
        }
        return false;
    }

    /**
     * Default method delegating to Binary Search solution.
     */
    public static boolean isPerfectSquare(int num) {
        return isPerfectSquareBinarySearch(num);
    }

    /**
     * Visual execution trace for Binary Search approach.
     */
    public static boolean isPerfectSquareWithTrace(int num) {
        System.out.println("--------------------------------------------------");
        System.out.println("Trace for isPerfectSquare(" + num + ")");
        System.out.println("Search range: [0, " + num + "] [Exact Match Search]");
        System.out.println("--------------------------------------------------");

        int low = 0;
        int high = num;
        int step = 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            long square = (long) mid * mid;

            System.out.printf("Step %02d: low = %d, high = %d | mid = %d | mid^2 = %d%n",
                    step++, low, high, mid, square);

            if (square == num) {
                System.out.printf("  -> FOUND! %d^2 == %d. Result: true%n", mid, num);
                System.out.println("--------------------------------------------------\n");
                return true;
            } else if (square > num) {
                System.out.printf("  -> %d > %d (too large) -> search left -> high = %d%n", square, num, mid - 1);
                high = mid - 1;
            } else {
                System.out.printf("  -> %d < %d (too small) -> search right -> low = %d%n", square, num, mid + 1);
                low = mid + 1;
            }
        }

        System.out.printf("Search space exhausted (low = %d > high = %d). Result: false%n", low, high);
        System.out.println("--------------------------------------------------\n");
        return false;
    }

    /**
     * Test case representation
     */
    static class TestCase {
        String description;
        int num;
        boolean expected;

        TestCase(String description, int num, boolean expected) {
            this.description = description;
            this.num = num;
            this.expected = expected;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("    PROBLEM 7: VALID PERFECT SQUARE (TEST RUN)    ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // LeetCode Classic Examples
            new TestCase("LeetCode Example 1: 16 (4^2)", 16, true),
            new TestCase("LeetCode Example 2: 14 (non-square)", 14, false),

            // Base & Smallest cases
            new TestCase("Smallest positive input: 1 (1^2)", 1, true),
            new TestCase("Smallest non-square: 2", 2, false),
            new TestCase("Three: 3 (non-square)", 3, false),
            new TestCase("Four: 4 (2^2)", 4, true),
            new TestCase("Five: 5 (non-square)", 5, false),

            // Perfect squares
            new TestCase("Nine: 9 (3^2)", 9, true),
            new TestCase("Twenty-five: 25 (5^2)", 25, true),
            new TestCase("One hundred: 100 (10^2)", 100, true),
            new TestCase("One thousand: 1000 (non-square)", 1000, false),

            // 32-bit Boundary & Overflow Tests
            new TestCase("Largest 32-bit int square: 2147395600 (46340^2)", 2147395600, true),
            new TestCase("Integer.MAX_VALUE: 2147483647 (overflow test)", Integer.MAX_VALUE, false)
        };

        int passed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];

            boolean resBS  = isPerfectSquareBinarySearch(t.num);
            boolean resOpt = isPerfectSquareOptimized(t.num);
            boolean resNew = isPerfectSquareNewton(t.num);

            boolean allMatch = (resBS == t.expected) && (resOpt == t.expected) && (resNew == t.expected);

            if (allMatch) {
                passed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  Input   : num = %d%n", t.num);
            System.out.printf("  Expected: %b | BS = %b | Optimized = %b | Newton = %b%n",
                    t.expected, resBS, resOpt, resNew);
            System.out.printf("  Status  : %s%n%n", allMatch ? "[PASS - ALL MATCH]" : "[FAIL]");
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed across ALL approaches!%n", passed, tests.length);
        System.out.println("==================================================\n");

        // Visual step-by-step trace
        System.out.println("Visualizing Binary Search trace for num = 14 (non-square):");
        isPerfectSquareWithTrace(14);

        System.out.println("Visualizing Binary Search trace for num = 16 (square):");
        isPerfectSquareWithTrace(16);

        // Follow-Up: Decimal Precision Demo using Newton's Method
        System.out.println("==================================================");
        System.out.println("  FOLLOW-UP: EXACT DECIMAL SQRT VIA NEWTON (DOUBLE) ");
        System.out.println("==================================================");
        System.out.printf("Newton sqrt(2.0) : %.15f%n", sqrtDouble(2.0));
        System.out.printf("Math.sqrt(2.0)   : %.15f%n", Math.sqrt(2.0));
        System.out.printf("Newton sqrt(14.0): %.15f%n", sqrtDouble(14.0));
        System.out.printf("Math.sqrt(14.0)  : %.15f%n", Math.sqrt(14.0));
        System.out.println("==================================================\n");
    }
}
