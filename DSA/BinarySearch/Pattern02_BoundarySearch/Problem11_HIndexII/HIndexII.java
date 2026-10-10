import java.util.Arrays;

/**
 * ============================================================================
 * Problem 11: H-Index II (LeetCode 275)
 * ============================================================================
 *
 * Given an array of integers citations sorted in ascending order,
 * return the researcher's h-index in O(log n) time.
 *
 * Implementations included:
 * 1. hIndexUser: User's First True template (low < high) with post-loop check
 * 2. hIndexClean: Closed template (low <= high) returning n - low directly
 * 3. hIndexLinear: O(n) Linear scan baseline
 * 4. hIndexWithTrace: Step-by-step console visualization of predicate evaluations
 * ============================================================================
 */
public class HIndexII {

    // -------------------------------------------------------------------------
    // Approach 1: User's First True Solution (low < high)
    // -------------------------------------------------------------------------
    public static int hIndexUser(int[] citations) {
        int n = citations.length;
        int low = 0;
        int high = n - 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            if (citations[mid] < n - mid) low = mid + 1;
            else high = mid;
        }

        return citations[high] < n - high ? 0 : n - high;
    }

    // -------------------------------------------------------------------------
    // Approach 2: Clean Closed Interval Template (while low <= high)
    // -------------------------------------------------------------------------
    public static int hIndexClean(int[] citations) {
        int n = citations.length;
        int low = 0, high = n - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (citations[mid] >= n - mid) {
                high = mid - 1; // Try to find a smaller index (larger h)
            } else {
                low = mid + 1;  // Citations too small, search right
            }
        }

        // low is guaranteed to land on the first index where citations[low] >= n - low
        return n - low;
    }

    // -------------------------------------------------------------------------
    // Approach 3: Linear Scan Baseline (O(n))
    // -------------------------------------------------------------------------
    public static int hIndexLinear(int[] citations) {
        int n = citations.length;
        for (int i = 0; i < n; i++) {
            if (citations[i] >= n - i) {
                return n - i;
            }
        }
        return 0;
    }

    // -------------------------------------------------------------------------
    // Visual Trace Helper: Step-by-Step Visualization
    // -------------------------------------------------------------------------
    public static void hIndexWithTrace(int[] citations) {
        System.out.println("\n=======================================================");
        System.out.println(" TRACE VISUALIZATION FOR LC 275 (H-INDEX II)");
        System.out.println(" Citations: " + Arrays.toString(citations));
        System.out.println("=======================================================");

        int n = citations.length;
        System.out.printf(" %-8s | %-12s | %-16s | %-12s%n",
                "Index", "Citations", "Candidate h (n-i)", "Valid (cit >= h)?");
        System.out.println("-------------------------------------------------------");
        for (int i = 0; i < n; i++) {
            int h = n - i;
            boolean valid = citations[i] >= h;
            System.out.printf(" %-8d | %-12d | %-16d | %-12b%n",
                    i, citations[i], h, valid);
        }
        System.out.println("-------------------------------------------------------");

        System.out.println("\nBinary Search Execution (Finding First True):");
        int low = 0, high = n - 1;
        int step = 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int candidateH = n - mid;
            boolean isTrue = citations[mid] >= candidateH;

            System.out.printf(" Step %d: low=%d, high=%d | mid=%d (cit=%d, h=%d) -> cit >= h is %b",
                    step++, low, high, mid, citations[mid], candidateH, isTrue);

            if (isTrue) {
                System.out.printf(" -> Valid! Try to find larger h (search left): high = %d%n", mid - 1);
                high = mid - 1;
            } else {
                System.out.printf(" -> Citations too small (search right): low = %d%n", mid + 1);
                low = mid + 1;
            }
        }

        int finalH = n - low;
        System.out.printf("\n Converged at low=%d -> Final h-index = n - low = %d - %d = %d%n",
                low, n, low, finalH);
        System.out.println("=======================================================\n");
    }

    // -------------------------------------------------------------------------
    // Test Case Container
    // -------------------------------------------------------------------------
    static class TestCase {
        String description;
        int[] citations;
        int expected;

        TestCase(String description, int[] citations, int expected) {
            this.description = description;
            this.citations = citations;
            this.expected = expected;
        }
    }

    // -------------------------------------------------------------------------
    // Main Test Suite Runner
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        TestCase[] testCases = new TestCase[]{
                new TestCase(
                        "LeetCode Example 1: Standard odd array",
                        new int[]{0, 1, 3, 5, 6},
                        3
                ),
                new TestCase(
                        "LeetCode Example 2: Short array with outlier",
                        new int[]{1, 2, 100},
                        2
                ),
                new TestCase(
                        "Single paper with 0 citations",
                        new int[]{0},
                        0
                ),
                new TestCase(
                        "Single paper with positive citations",
                        new int[]{100},
                        1
                ),
                new TestCase(
                        "All papers have 0 citations",
                        new int[]{0, 0, 0, 0},
                        0
                ),
                new TestCase(
                        "All papers have large citations >= n",
                        new int[]{10, 11, 12},
                        3
                ),
                new TestCase(
                        "Two papers: Both zero",
                        new int[]{0, 0},
                        0
                ),
                new TestCase(
                        "Two papers: [0, 1]",
                        new int[]{0, 1},
                        1
                ),
                new TestCase(
                        "Two papers: [1, 1]",
                        new int[]{1, 1},
                        1
                ),
                new TestCase(
                        "Consecutive integers [1..7]",
                        new int[]{1, 2, 3, 4, 5, 6, 7},
                        4
                ),
                new TestCase(
                        "Repeated citation counts with zeroes",
                        new int[]{0, 0, 4, 4},
                        2
                ),
                new TestCase(
                        "Borderline tie [0, 1, 2, 5, 6]",
                        new int[]{0, 1, 2, 5, 6},
                        2
                )
        };

        System.out.println("=========================================================================================");
        System.out.printf("%-5s | %-42s | %-8s | %-8s | %-8s | %-8s | %-6s%n",
                "Test#", "Description", "Expected", "User", "Clean", "Linear", "Status");
        System.out.println("=========================================================================================");

        int passed = 0;
        int testIndex = 1;

        for (TestCase tc : testCases) {
            int resUser = hIndexUser(tc.citations);
            int resClean = hIndexClean(tc.citations);
            int resLinear = hIndexLinear(tc.citations);

            boolean match = (resUser == tc.expected)
                    && (resClean == tc.expected)
                    && (resLinear == tc.expected);

            String status = match ? "[PASS]" : "[FAIL]";
            if (match) passed++;

            System.out.printf("#%-4d | %-42s | %-8d | %-8d | %-8d | %-8d | %s%n",
                    testIndex++,
                    tc.description.length() > 42 ? tc.description.substring(0, 39) + "..." : tc.description,
                    tc.expected,
                    resUser,
                    resClean,
                    resLinear,
                    status);

            if (!match) {
                System.err.printf("   MISMATCH in '%s': expected=%d, user=%d, clean=%d, linear=%d%n",
                        tc.description, tc.expected, resUser, resClean, resLinear);
            }
        }

        System.out.println("=========================================================================================");
        System.out.printf(" SUMMARY: %d / %d Tests Passed%n", passed, testCases.length);
        System.out.println("=========================================================================================");

        // Run interactive visual trace on Example 1
        hIndexWithTrace(new int[]{0, 1, 3, 5, 6});
    }
}
