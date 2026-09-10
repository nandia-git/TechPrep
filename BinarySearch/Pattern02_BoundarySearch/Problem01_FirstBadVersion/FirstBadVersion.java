/**
 * Problem 4: First Bad Version (LeetCode 278)
 * Pattern: Pure FIRST TRUE Boundary Binary Search
 *
 * Core Concept:
 * Versions [1, 2, ..., n].
 * All versions after a bad version are also bad.
 * isBadVersion API returns: [false, false, ..., false, true, true, ..., true]
 * Find the FIRST TRUE index where isBadVersion(v) is true.
 */

/**
 * Mock base class provided by LeetCode.
 * Encapsulates the target bad version and tracks API call counts.
 */
class VersionControl {
    protected int firstBad;
    protected int apiCalls;

    public VersionControl() {
        this.firstBad = 1;
        this.apiCalls = 0;
    }

    public void setFirstBad(int firstBad) {
        this.firstBad = firstBad;
        this.apiCalls = 0;
    }

    public int getApiCalls() {
        return apiCalls;
    }

    /**
     * The mock API defined by LeetCode.
     */
    public boolean isBadVersion(int version) {
        apiCalls++;
        return version >= firstBad;
    }
}

public class FirstBadVersion extends VersionControl {

    /**
     * Canonical FIRST TRUE Binary Search.
     *
     * Time Complexity:  O(log n) API calls
     * Space Complexity: O(1)
     *
     * @param n Number of versions [1, 2, ..., n]
     * @return The first bad version
     */
    public int firstBadVersion(int n) {
        int low = 1;
        int high = n;

        // FIRST TRUE pattern: find smallest version where isBadVersion is true
        while (low < high) {
            // CRITICAL: Prevent 32-bit integer overflow when high + low > Integer.MAX_VALUE
            int mid = low + (high - low) / 2;

            if (isBadVersion(mid)) {
                // mid is bad, might be the FIRST bad version -> KEEP mid
                high = mid;
            } else {
                // mid is good, first bad version must be strictly after mid
                low = mid + 1;
            }
        }

        // Loop converges to low == high (the first bad version)
        return low;
    }

    /**
     * Helper version with step-by-step execution trace for learning/visualization.
     */
    public int firstBadVersionWithTrace(int n) {
        System.out.println("--------------------------------------------------");
        System.out.printf("Trace for n = %d, actual firstBad = %d%n", n, this.firstBad);
        System.out.println("Search range: [1, " + n + "] [Find FIRST TRUE]");
        System.out.println("--------------------------------------------------");

        int low = 1;
        int high = n;
        int step = 1;

        while (low < high) {
            int mid = low + (high - low) / 2;
            boolean bad = isBadVersion(mid);

            System.out.printf("Step %02d: low = %d, high = %d | mid = %d -> isBadVersion(%d) = %b%n",
                    step++, low, high, mid, mid, bad);

            if (bad) {
                System.out.printf("         mid is BAD  -> could be first bad -> keep mid -> high = %d%n", mid);
                high = mid;
            } else {
                System.out.printf("         mid is GOOD -> first bad must be after mid -> low = %d%n", mid + 1);
                low = mid + 1;
            }
        }

        System.out.printf("Converged at low == high == %d (Result = %d)%n", low, low);
        System.out.printf("Total API Calls Made: %d (Theoretical max = %d)%n",
                getApiCalls(), (int) Math.ceil(Math.log(n) / Math.log(2)));
        System.out.println("--------------------------------------------------\n");
        return low;
    }

    /**
     * Test case representation
     */
    static class TestCase {
        String description;
        int n;
        int firstBad;

        TestCase(String description, int n, int firstBad) {
            this.description = description;
            this.n = n;
            this.firstBad = firstBad;
        }
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("    PROBLEM 4: FIRST BAD VERSION (TEST RUN)       ");
        System.out.println("==================================================\n");

        TestCase[] tests = new TestCase[] {
            // LeetCode Classic Examples
            new TestCase("Middle bad version (LeetCode Example 1)", 5, 4),
            new TestCase("Single version (LeetCode Example 2)", 1, 1),

            // Boundary cases
            new TestCase("First version is bad (boundary start)", 5, 1),
            new TestCase("Last version is bad (boundary end)", 5, 5),

            // Two-version cases
            new TestCase("Two versions, first is bad", 2, 1),
            new TestCase("Two versions, second is bad", 2, 2),

            // Even & Odd ranges
            new TestCase("Even range (n = 10, bad = 7)", 10, 7),
            new TestCase("Odd range (n = 11, bad = 6)", 11, 6),
            new TestCase("Early bad version (n = 100, bad = 2)", 100, 2),

            // Large ranges
            new TestCase("Large range: 1 million versions (bad = 654321)", 1000000, 654321),

            // Integer Overflow Test (Crucial for 32-bit signed ints)
            new TestCase("Integer.MAX_VALUE (2147483647) - overflow prevention test",
                    Integer.MAX_VALUE, 2147483644)
        };

        FirstBadVersion solver = new FirstBadVersion();
        int passed = 0;

        for (int i = 0; i < tests.length; i++) {
            TestCase t = tests[i];
            solver.setFirstBad(t.firstBad);

            int actual = solver.firstBadVersion(t.n);
            int calls = solver.getApiCalls();
            boolean isPass = (actual == t.firstBad);

            if (isPass) {
                passed++;
            }

            System.out.printf("Test %02d: %s%n", (i + 1), t.description);
            System.out.printf("  Input   : n = %d, expected firstBad = %d%n", t.n, t.firstBad);
            System.out.printf("  Result  : %d | Status: %s | API Calls: %d%n%n",
                    actual, isPass ? "[PASS]" : "[FAIL]", calls);
        }

        System.out.println("==================================================");
        System.out.printf("TEST SUMMARY: %d/%d Tests Passed successfully!%n", passed, tests.length);
        System.out.println("==================================================\n");

        // Visual step-by-step trace
        System.out.println("Step-by-step trace visualization on n = 10, firstBad = 7:");
        FirstBadVersion tracer = new FirstBadVersion();
        tracer.setFirstBad(7);
        tracer.firstBadVersionWithTrace(10);
    }
}
