import java.util.Arrays;

/**
 * ============================================================================
 * Problem 25: Koko Eating Bananas (LeetCode 875 - Medium)
 * ============================================================================
 *
 * Given n piles of bananas and h hours, find the minimum integer eating speed k
 * (bananas/hour) such that Koko can eat all the bananas within h hours.
 *
 * Constraints:
 * - 1 <= piles.length <= 10^4
 * - piles.length <= h <= 10^9
 * - 1 <= piles[i] <= 10^9
 *
 * Implementations included:
 * 1. minEatingSpeedUser: User's First True Binary Search with Early Pruning
 * 2. minEatingSpeedCanonical: Canonical First True Template Solution
 * 3. minEatingSpeedWithTrace: Step-by-step visual trace of speed evaluation
 * ============================================================================
 */
public class KokoEatingBananas {

    // -------------------------------------------------------------------------
    // Approach 1: User's First True Solution with Early Exit
    // -------------------------------------------------------------------------
    public static int minEatingSpeedUser(int[] piles, int h) {
        long low = 1;
        long high = 0;

        for (int pile : piles) {
            high = Math.max(high, pile);
        }

        // Pattern: First True (F F F F T T T T)
        while (low < high) {
            long mid = low + (high - low) / 2;

            if (isValid(mid, piles, h)) {
                high = mid; // Feasible speed: can we go slower?
            } else {
                low = mid + 1; // Infeasible speed: must go faster
            }
        }

        return (int) low;
    }

    private static boolean isValid(long k, int[] piles, int h) {
        long hoursRequired = 0;

        for (int pile : piles) {
            hoursRequired += (pile + k - 1) / k;

            if (hoursRequired > h) {
                return false; // Early pruning optimization
            }
        }

        return true;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Canonical Template B (First True) Solution
    // -------------------------------------------------------------------------
    public static int minEatingSpeedCanonical(int[] piles, int h) {
        int low = 1;
        int high = 0;
        for (int p : piles) {
            if (p > high) high = p;
        }

        while (low < high) {
            int mid = low + (high - low) / 2;

            if (canFinish(piles, h, mid)) {
                high = mid; // Keep mid as viable candidate
            } else {
                low = mid + 1; // Eliminate mid
            }
        }

        return low;
    }

    private static boolean canFinish(int[] piles, int h, int k) {
        long totalHours = 0;
        for (int pile : piles) {
            // Alternative overflow-safe ceiling: (pile - 1) / k + 1
            totalHours += (long) (pile + k - 1) / k;
            if (totalHours > h) {
                return false;
            }
        }
        return totalHours <= h;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper
    // -------------------------------------------------------------------------
    public static int minEatingSpeedWithTrace(int[] piles, int h) {
        System.out.printf("%n  === TRACE: piles=%s, h=%d ===%n", Arrays.toString(piles), h);
        int low = 1, high = 0;
        for (int p : piles) if (p > high) high = p;

        int step = 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            long hoursNeeded = 0;
            for (int p : piles) hoursNeeded += (long) (p + mid - 1) / mid;
            boolean feasible = hoursNeeded <= h;

            System.out.printf("  Step %2d: [low=%d, high=%d] -> candidate speed k=%d | hours needed: %d vs allowed: %d -> %s%n",
                    step++, low, high, mid, hoursNeeded, h,
                    feasible ? "FEASIBLE (high = mid)" : "TOO SLOW (low = mid + 1)");

            if (feasible) {
                high = mid;
            } else {
                low = mid + 1;
            }
        }

        System.out.printf("  --> Optimal Minimum Eating Speed k = %d%n", low);
        return low;
    }

    // -------------------------------------------------------------------------
    // Test Harness & Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println(" Problem 25: Koko Eating Bananas (LeetCode 875)");
        System.out.println(" Verification Test Suite & Edge Case Audit");
        System.out.println("============================================================================");

        TestCase[] tests = new TestCase[]{
            // 1. LeetCode Example 1
            new TestCase("LC Example 1: Standard case", new int[]{3, 6, 7, 11}, 8, 4),

            // 2. LeetCode Example 2 (h == piles.length -> max(piles))
            new TestCase("LC Example 2: h equals piles length", new int[]{30, 11, 23, 4, 20}, 5, 30),

            // 3. LeetCode Example 3
            new TestCase("LC Example 3: Non-boundary speed", new int[]{30, 11, 23, 4, 20}, 6, 23),

            // 4. Single pile exact division
            new TestCase("Single pile exact division: [100], h=4", new int[]{100}, 4, 25),

            // 5. Single pile ceiling division
            new TestCase("Single pile ceil division: [100], h=3", new int[]{100}, 3, 34),

            // 6. Large h: speed = 1 suffices
            new TestCase("Large h (k=1 suffices): [2, 3, 5], h=100", new int[]{2, 3, 5}, 100, 1),

            // 7. Minimal possible piles (all 1s)
            new TestCase("Minimal pile sizes: [1, 1, 1], h=3", new int[]{1, 1, 1}, 3, 1),

            // 8. All equal piles
            new TestCase("All equal piles: [10, 10, 10, 10], h=8", new int[]{10, 10, 10, 10}, 8, 5),

            // 9. Skewed distribution: one giant pile, multiple small
            new TestCase("Skewed distribution: [1, 1, 1, 100], h=5", new int[]{1, 1, 1, 100}, 5, 50),

            // 10. Large values: 3 piles of 10^9, h = 10^9 -> k=3 takes 1,000,000,002 hours, so k=4 is required
            new TestCase("Large values: [10^9, 10^9, 10^9], h=10^9", new int[]{1000000000, 1000000000, 1000000000}, 1000000000, 4),

            // 11. Two element array
            new TestCase("Two element array: [5, 10], h=3", new int[]{5, 10}, 3, 5),

            // 12. Large scale test (N = 10,000 piles of 10^9)
            buildLargeTest(10000, 1000000000, 20000, 500000000, "Large scale: 10,000 piles of 10^9, h=20,000")
        };

        int passed = 0;
        int failed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase tc = tests[i];
            int userRes = minEatingSpeedUser(tc.piles, tc.h);
            int canonicalRes = minEatingSpeedCanonical(tc.piles, tc.h);

            boolean passUser = (userRes == tc.expected);
            boolean passCanonical = (canonicalRes == tc.expected);
            boolean pass = passUser && passCanonical;

            System.out.printf("Test %2d: %-52s%n", (i + 1), tc.description);
            System.out.printf("         piles length: %d | h: %d | Expected: %d%n",
                    tc.piles.length, tc.h, tc.expected);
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
        System.out.println(" Visual Trace Demonstration (LC Example 1: piles=[3, 6, 7, 11], h=8)");
        System.out.println("============================================================================");
        minEatingSpeedWithTrace(new int[]{3, 6, 7, 11}, 8);

        System.out.println("\n============================================================================");
        System.out.printf(" Test Suite Summary: %d Passed, %d Failed (Total %d)%n", passed, failed, tests.length);
        System.out.println("============================================================================");

        if (failed > 0) {
            throw new RuntimeException(failed + " tests failed!");
        }
    }

    private static TestCase buildLargeTest(int size, int pileVal, int h, int expected, String desc) {
        int[] arr = new int[size];
        Arrays.fill(arr, pileVal);
        return new TestCase(desc, arr, h, expected);
    }

    private static class TestCase {
        String description;
        int[] piles;
        int h;
        int expected;

        TestCase(String description, int[] piles, int h, int expected) {
            this.description = description;
            this.piles = piles;
            this.h = h;
            this.expected = expected;
        }
    }
}
