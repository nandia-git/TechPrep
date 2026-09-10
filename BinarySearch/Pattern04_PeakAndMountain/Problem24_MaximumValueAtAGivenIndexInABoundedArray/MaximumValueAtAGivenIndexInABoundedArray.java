import java.util.Arrays;

/**
 * ============================================================================
 * Problem 24: Maximum Value at a Given Index in a Bounded Array (LeetCode 1802)
 * ============================================================================
 *
 * You are given three positive integers: n, index, and maxSum.
 * Construct an array nums (0-indexed) of length n such that:
 * 1. nums[i] is a positive integer (nums[i] >= 1).
 * 2. |nums[i] - nums[i + 1]| <= 1 for 0 <= i < n - 1.
 * 3. sum(nums) <= maxSum.
 * 4. nums[index] is maximized.
 *
 * Constraints:
 * - 1 <= n <= maxSum <= 10^9
 * - 0 <= index < n
 *
 * Implementations included:
 * 1. maxValueUser: User's Last True Binary Search with Algebraic Formulas
 * 2. maxValueCanonical: Clean Modular Implementation with Reusable Slope Helper
 * 3. maxValueWithTrace: Step-by-step visual trace of the binary search
 * ============================================================================
 */
public class MaximumValueAtAGivenIndexInABoundedArray {

    // -------------------------------------------------------------------------
    // Approach 1: User's Last True Binary Search Solution
    // -------------------------------------------------------------------------
    public static int maxValueUser(int n, int index, int maxSum) {
        int low = 1;
        int high = maxSum;

        // Pattern: Last True (T T T T F F)
        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (!canBePeak(mid, n, index, maxSum)) {
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        return high;
    }

    public static boolean canBePeak(int peakVal, int n, int index, int maxSum) {
        int elementsOnLeft = index;
        int elementsOnRight = n - index - 1;

        long sumOfLeftElements = 0;

        if (peakVal - elementsOnLeft - 2 <= 0) {
            sumOfLeftElements = (long) (peakVal - 1) * peakVal / 2
                    + elementsOnLeft - (peakVal - 1);
        } else {
            sumOfLeftElements = ((long) (peakVal - 1) * peakVal
                    - (long) (peakVal - elementsOnLeft - 1) * (peakVal - elementsOnLeft)) / 2;
        }

        long sumOfRightElements = 0;

        if (peakVal - elementsOnRight - 2 <= 0) {
            sumOfRightElements = (long) (peakVal - 1) * peakVal / 2
                    + elementsOnRight - (peakVal - 1);
        } else {
            sumOfRightElements = ((long) (peakVal - 1) * peakVal
                    - (long) (peakVal - elementsOnRight - 1) * (peakVal - elementsOnRight)) / 2;
        }

        long minSum = sumOfLeftElements + peakVal + sumOfRightElements;
        return minSum <= maxSum;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical Modular Solution with DRY Helper
    // -------------------------------------------------------------------------
    public static int maxValueCanonical(int n, int index, int maxSum) {
        int low = 1;
        int high = maxSum;

        while (low <= high) {
            int mid = low + (high - low) / 2;

            if (isFeasible(mid, n, index, maxSum)) {
                low = mid + 1; // Try a taller peak
            } else {
                high = mid - 1; // Exceeded budget
            }
        }

        return high;
    }

    private static boolean isFeasible(long peakVal, int n, int index, int maxSum) {
        long leftCount = index;
        long rightCount = n - index - 1;

        long totalSum = peakVal + calculateSideSum(leftCount, peakVal) + calculateSideSum(rightCount, peakVal);
        return totalSum <= maxSum;
    }

    /**
     * Calculates the minimal sum of 'count' elements adjacent to 'peakVal'
     * with consecutive decrements of 1, bottoming out at 1.
     */
    private static long calculateSideSum(long count, long peakVal) {
        if (count == 0) {
            return 0;
        }

        // The slope decrements from (peakVal - 1) down to 1
        long maxDrop = peakVal - 1;

        if (count >= maxDrop) {
            // Case A: Slope hits 1; remaining slots are padded with 1s
            long triangleSum = maxDrop * (maxDrop + 1) / 2;
            long paddingSum = count - maxDrop;
            return triangleSum + paddingSum;
        } else {
            // Case B: Slope never reaches 1 (pure trapezoid)
            long smallestVal = peakVal - count;
            return (smallestVal + (peakVal - 1)) * count / 2;
        }
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static int maxValueWithTrace(int n, int index, int maxSum) {
        System.out.printf("%n  === TRACE: n=%d, index=%d, maxSum=%d ===%n", n, index, maxSum);
        int low = 1, high = maxSum;
        int step = 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            long leftSum = calculateSideSum(index, mid);
            long rightSum = calculateSideSum(n - index - 1, mid);
            long totalSum = mid + leftSum + rightSum;
            boolean feasible = totalSum <= maxSum;

            System.out.printf("  Step %2d: [low=%d, high=%d] -> mid=%d | leftSum=%d, peak=%d, rightSum=%d => total=%d vs maxSum=%d -> %s%n",
                    step++, low, high, mid, leftSum, mid, rightSum, totalSum, maxSum,
                    feasible ? "FEASIBLE (low = mid + 1)" : "EXCEEDED (high = mid - 1)");

            if (feasible) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        System.out.printf("  --> Optimal Maximum Peak Value: %d%n", high);
        return high;
    }

    // -------------------------------------------------------------------------
    // Test Harness & Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 24: Maximum Value at a Given Index in a Bounded Array (LC 1802)");
        System.out.println(" Verification Test Suite & Edge Case Audit");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. LeetCode Example 1
            new TestCase("LC Example 1: Standard mountain", 4, 2, 6, 2),

            // 2. LeetCode Example 2
            new TestCase("LC Example 2: Non-centered peak", 6, 1, 10, 3),

            // 3. Single element array (n = 1, index = 0)
            new TestCase("Single element array (n = 1)", 1, 0, 1000000000, 1000000000),

            // 4. Single element array small
            new TestCase("Single element array small (maxSum = 1)", 1, 0, 1, 1),

            // 5. Minimal sum (maxSum == n): all elements must be 1
            new TestCase("Minimal sum (maxSum == n): all 1s", 5, 2, 5, 1),

            // 6. Peak at leftmost boundary (index = 0)
            new TestCase("Peak at index 0 (left boundary)", 4, 0, 14, 5),

            // 7. Peak at rightmost boundary (index = n - 1)
            new TestCase("Peak at index n - 1 (right boundary)", 4, 3, 14, 5),

            // 8. Symmetrical mountain centered at index 2
            new TestCase("Symmetric mountain: [2, 3, 4, 3, 2] sum=14", 5, 2, 14, 4),

            // 9. Peak with no floor at 1: [33, 34, 33] sum = 100
            new TestCase("Slopes never reach 1: [33, 34, 33]", 3, 1, 100, 34),

            // 10. Massive 1s padding: n = 1000, index = 500, maxSum = 1005
            new TestCase("Massive 1s padding: n=1000, index=500, maxSum=1005", 1000, 500, 1005, 3),

            // 11. Maximum constraints: n = 10^9, index = 5*10^8, maxSum = 10^9
            new TestCase("Extreme bounds: n=10^9, maxSum=10^9", 1000000000, 500000000, 1000000000, 1),

            // 12. Tight adjacent progression: [2, 3, 4] sum = 9
            new TestCase("Exact fit progression: n=3, index=2, maxSum=9", 3, 2, 9, 4),

            // 13. Two element array: peak at 0
            new TestCase("Two element array: n=2, index=0, maxSum=7", 2, 0, 7, 4),

            // 14. Two element array: peak at 1
            new TestCase("Two element array: n=2, index=1, maxSum=7", 2, 1, 7, 4)
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            int userRes = maxValueUser(tc.n, tc.index, tc.maxSum);
            int canonicalRes = maxValueCanonical(tc.n, tc.index, tc.maxSum);

            boolean passUser = (userRes == tc.expected);
            boolean passCanonical = (canonicalRes == tc.expected);
            boolean pass = passUser && passCanonical;

            System.out.printf("Test %2d: %-52s%n", (i + 1), tc.description);
            System.out.printf("         n: %d | index: %d | maxSum: %d | Expected: %d%n",
                    tc.n, tc.index, tc.maxSum, tc.expected);
            System.out.printf("         User: res=%d -> %s | Canonical: res=%d -> %s%n",
                    userRes, passUser ? "[PASS]" : "[FAIL]",
                    canonicalRes, passCanonical ? "[PASS]" : "[FAIL]");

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
        System.out.println(" Visual Trace Demonstration (LC Example 1: n=4, index=2, maxSum=6)");
        System.out.println("============================================================================");
        maxValueWithTrace(4, 2, 6);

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
        int index;
        int maxSum;
        int expected;

        TestCase(String description, int n, int index, int maxSum, int expected) {
            this.description = description;
            this.n = n;
            this.index = index;
            this.maxSum = maxSum;
            this.expected = expected;
        }
    }
}
